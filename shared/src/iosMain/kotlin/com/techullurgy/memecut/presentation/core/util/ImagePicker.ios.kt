package com.techullurgy.memecut.presentation.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSItemProvider
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

@Composable
actual fun rememberImagePicker(onPicked: (ByteArray) -> Unit): ImagePicker {
    val currentOnPicked by rememberUpdatedState(onPicked)

    return remember {
        object : ImagePicker {
            // The picker only holds its delegate weakly, so keep a strong reference here.
            private var delegate: PickerDelegate? = null

            override fun launch() {
                val configuration = PHPickerConfiguration().apply {
                    selectionLimit = 1
                    filter = PHPickerFilter.imagesFilter
                }
                val picker = PHPickerViewController(configuration)
                val pickerDelegate = PickerDelegate { bytes ->
                    delegate = null
                    currentOnPicked(bytes)
                }
                delegate = pickerDelegate
                picker.delegate = pickerDelegate

                var top: UIViewController? = UIApplication.sharedApplication.keyWindow?.rootViewController
                while (top?.presentedViewController != null) top = top.presentedViewController
                top?.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

private class PickerDelegate(
    private val onBytes: (ByteArray) -> Unit
) : NSObject(), PHPickerViewControllerDelegateProtocol {

    @OptIn(ExperimentalForeignApi::class)
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
        val provider: NSItemProvider = result.itemProvider
        provider.loadDataRepresentationForTypeIdentifier("public.image") { data: NSData?, _: NSError? ->
            val bytes = data?.let { d ->
                ByteArray(d.length.toInt()).also { out ->
                    if (out.isNotEmpty()) out.usePinned { memcpy(it.addressOf(0), d.bytes, d.length) }
                }
            }
            if (bytes != null) {
                dispatch_async(dispatch_get_main_queue()) { onBytes(bytes) }
            }
        }
    }
}
