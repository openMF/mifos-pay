/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.repositoryImpl

import com.russhwolf.settings.Settings
import kpt.core.base.data.annotation.FromQualifier
import kpt.core.base.data.annotation.RepositoryBinding
import org.mifos.authenticator.passcode.PasscodeStorageAdapter

/** Multiplatform-Settings key for the user's passcode (string). */
const val PASSCODE_STORAGE_KEY = "org.mifospay.mifos.passcode"

/**
 * [PasscodeStorageAdapter] implementation backed by
 * `com.russhwolf.settings.Settings`. Single-key layout — just the passcode
 * itself. The biometric registration blob lives in a separate adapter
 * ([BiometricsSetupAdapterImpl]) since v2.2.0 of the library decoupled the
 * two surfaces.
 *
 * The passcode is kept in the encrypted `named("secure")` store
 * ([secureSettings]). Builds before MW-350 wrote it to the plain store
 * ([settings]); [loadPasscode] copies such a value into the secure store, so
 * existing users keep their passcode. The plaintext copy is deleted on a later
 * launch, once the secure store has returned the value: on the web that store
 * persists asynchronously, or not at all when WebCrypto is unavailable.
 *
 * **Called by the library only.** App code should not invoke these methods
 * directly — they're the contract the passcode library uses to persist its
 * state. App-side reads of "is a passcode set" should go via
 * [cmp.navigation.registry.app.ForkAppViewModel.isPasscodeCreated], which
 * canonicalises the blank-vs-absent check.
 *
 * [loadPasscode] returns `null` for both absent and blank values, so the
 * library treats them identically as "no passcode set."
 */
@RepositoryBinding(binds = PasscodeStorageAdapter::class)
class ForkPasscodeAdapterImpl(
    private val settings: Settings,
    @FromQualifier("secure") private val secureSettings: Settings,
) : PasscodeStorageAdapter {
    /** Whether the secure value was copied by this instance, so it may not be persisted yet. */
    private var copiedThisSession = false

    override fun savePasscode(passcode: String) {
        secureSettings.putString(PASSCODE_STORAGE_KEY, passcode)
        settings.remove(PASSCODE_STORAGE_KEY)
    }

    override fun loadPasscode(): String? {
        val passcode = secureSettings.getString(PASSCODE_STORAGE_KEY, "")
        if (passcode.isNotBlank()) {
            if (!copiedThisSession) settings.remove(PASSCODE_STORAGE_KEY)
            return passcode
        }

        return settings.getString(PASSCODE_STORAGE_KEY, "")
            .takeIf { it.isNotBlank() }
            ?.also { legacy ->
                copiedThisSession = true
                secureSettings.putString(PASSCODE_STORAGE_KEY, legacy)
            }
    }

    override fun deletePasscode() {
        secureSettings.remove(PASSCODE_STORAGE_KEY)
        settings.remove(PASSCODE_STORAGE_KEY)
    }
}
