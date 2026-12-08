package com.techullurgy.memecut.presentation.core

import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.allDrawableResources

internal val memeTemplates = Res
    .allDrawableResources
    .filterKeys { it.startsWith("meme_template") }
    .map { (key, value) ->
        MemeTemplate(
            id = key,
            drawable = value
        )
    }