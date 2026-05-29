package de.fhe.wla_app.utils.enums

sealed class PageState<T> (val data: T? = null, val message: String? = null) {
    class Success<T>(data: T) : PageState<T>(data)
    class Loading<T>(data: T? = null) : PageState<T>(data)
    class Error<T>(message: String, data: T? = null) : PageState<T>(data, message)
    class Empty<T> : PageState<T>()
}
