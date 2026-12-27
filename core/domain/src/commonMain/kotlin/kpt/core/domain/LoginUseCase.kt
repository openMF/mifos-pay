/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.domain

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kpt.core.common.utils.OpenForMokkery
import kpt.core.data.repository.AuthenticationRepository
import kpt.core.data.repository.ClientRepository
import kpt.core.datastore.prefs.ForkPreferencesRepository
import kpt.core.model.fork.user.UserInfo

/**
 * The credentials were accepted, but the account's client could not be loaded.
 *
 * @param message Diagnostic message, not meant for the user.
 * @param cause The underlying failure, if any.
 */
class ClientUnavailableException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

/** Logs a user in: authenticates, stores the session token and loads the client and user info into preferences. */
@OpenForMokkery
class LoginUseCase(
    private val repository: AuthenticationRepository,
    private val clientRepository: ClientRepository,
    private val userPreferencesRepository: ForkPreferencesRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Authenticates the user, persists the session token + resolved client/user
     * info into preferences, and returns the [UserInfo] on success. Throws on any
     * failure, with [ClientUnavailableException] when the credentials were accepted
     * but no client could be loaded — the caller (LoginViewModel's SubmitHandler) maps the thrown
     * exception to its Failed state and surfaces a feature StringResource. The
     * exception messages below are diagnostic (not surfaced verbatim to the user).
     */
    suspend operator fun invoke(username: String, password: String): UserInfo {
        val userInfo = try {
            withContext(ioDispatcher) {
                repository.authenticate(username, password)
            }
        } catch (e: Exception) {
            throw IllegalStateException("Invalid credentials", e)
        }

        if (userInfo.clients.isEmpty()) {
            throw ClientUnavailableException("No clients found")
        }

        return persistSession(userInfo)
    }

    private suspend fun persistSession(userInfo: UserInfo): UserInfo {
        withContext(ioDispatcher) {
            userPreferencesRepository.updateToken(userInfo.base64EncodedAuthenticationKey)
        }

        val client = try {
            withContext(ioDispatcher) {
                clientRepository.getClient(userInfo.clients.first())
            }
        } catch (e: Exception) {
            userPreferencesRepository.logOut()
            throw ClientUnavailableException("No client found", e)
        }

        withContext(ioDispatcher) {
            userPreferencesRepository.updateClientInfo(client)
            userPreferencesRepository.updateUserInfo(userInfo)
        }

        return userInfo
    }
}
