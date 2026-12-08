package com.techullurgy.memecut.presentation.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.browser.document
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader

@Composable
actual fun rememberImagePicker(onPicked: (ByteArray) -> Unit): ImagePicker {
    val currentOnPicked by rememberUpdatedState(onPicked)

    return remember {
        object : ImagePicker {
            override fun launch() {
                val input = document.createElement("input") as HTMLInputElement
                input.type = "file"
                input.accept = "image/*"
                input.onchange = {
                    val file = input.files?.item(0)
                    if (file != null) {
                        val reader = FileReader()
                        reader.onload = {
                            val buffer = reader.result.unsafeCast<ArrayBuffer>()
                            currentOnPicked(Int8Array(buffer).unsafeCast<ByteArray>())
                            null
                        }
                        reader.readAsArrayBuffer(file)
                    }
                    null
                }
                input.click()
            }
        }
    }
}
