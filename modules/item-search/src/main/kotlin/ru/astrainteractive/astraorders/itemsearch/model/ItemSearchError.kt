package ru.astrainteractive.astraorders.itemsearch.model

internal sealed class ItemSearchError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class ServerFileMissing(val path: String) : ItemSearchError("The server jar has no $path")
    class ReadFailed(cause: Throwable) : ItemSearchError("The item names could not be read", cause)
    class SaveFailed(cause: Throwable) : ItemSearchError("The item names could not be saved", cause)
    class DownloadFailed(cause: Throwable) : ItemSearchError("The item names could not be downloaded", cause)
}
