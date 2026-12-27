# `core/domain`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_DOMAIN.md`
> **Measured:** 2 Kotlin files, 0 test files

## Principal types

`ClientUnavailableException`, `LoginUseCase`

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

<!-- api-docs:begin module=core/domain sha=1928efb7e188f340d4894d1693f9ed7104867c98 -->
## API reference

_Generated from `core/domain` at tree `1928efb7e188` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/domain/src/commonMain/kotlin/kpt/core/domain/LoginUseCase.kt`

```kotlin
class ClientUnavailableException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)
```
The credentials were accepted, but the account's client could not be loaded.

<details><summary>Used in the template — <code>feature/auth/src/commonMain/kotlin/kpt/feature/auth/login/LoginViewModel.kt:72</code></summary>

```kotlin
                        // The resource, not its text: the screen resolves it, so the state stays
                        // synchronous and testable on every target.
                        val message = if (submitState.error is ClientUnavailableException) {
                            Res.string.feature_auth_error_client_unavailable
                        } else {
                            Res.string.feature_auth_error_login_failed
                        }
```

</details>

```kotlin
class LoginUseCase(
```
Logs a user in: authenticates, stores the session token and loads the client and user info into preferences.

<details><summary>Used in the template — <code>feature/auth/src/commonMain/kotlin/kpt/feature/auth/login/LoginViewModel.kt:34</code></summary>

```kotlin
/** View model for the login screen; authenticates with username and password and drives the status dialog. */
class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val instanceConfigManager: InstanceConfigManager,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<LoginState, LoginEvent, LoginAction>(
    initialState = savedStateHandle.getSerialized(KEY_STATE)
```

</details>

### `core/domain/src/commonMain/kotlin/kpt/core/domain/di/DomainModule.kt`

```kotlin
val DomainModule = module
```
Koin module providing the domain use cases.

---

_2 type(s), 1 function(s)/property(ies); 3 carry KDoc at source; 0 authored example(s); 2 live call site(s)._
<!-- api-docs:end -->
