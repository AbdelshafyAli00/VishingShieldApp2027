package com.vishingshield.ai.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.initials
import com.vishingshield.ai.ui.theme.LocalAppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/*
 دايرة صورة المستخدم: الصورة لو موجودة، وإلا الحروف الأولى من الاسم.
 مستخدمة في صفحة البروفايل وصفحة التعديل وكارت Settings، فشكلها واحد في كل مكان.
 لو لسه مفيش اسم بتظهر أيقونة شخص.
*/
@Composable
fun ProfileAvatar(
    profile: UserProfile,
    size: Dp,
    textSize: TextUnit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val path = profile.photoPath

    // الصورة بتتحمّل في الخلفية (بحجم صغير) وتتعاد لما الملف يتغير
    val photo by produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = if (path == null) null else withContext(Dispatchers.IO) {
            loadPhoto(path)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = photo
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else if (profile.initials.isBlank()) {
            // لسه مفيش اسم: أيقونة شخص بدل الحروف
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(size * 0.55f)
            )
        } else {
            Text(
                text = profile.initials,
                color = appColors.textPrimary,
                fontSize = textSize,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// بتحمّل الصورة بحجم أقصاه ~512px (عشان صور الموبايل الكبيرة ما تاكلش الذاكرة) وتعدّل الدوران
private fun loadPhoto(path: String, maxSize: Int = 512): ImageBitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSize && bounds.outHeight / (sample * 2) >= maxSize) {
            sample *= 2
        }

        val decoded = BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = sample
            }
        ) ?: return null

        val degrees = when (
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val result = if (degrees == 0f) decoded else Bitmap.createBitmap(
            decoded,
            0,
            0,
            decoded.width,
            decoded.height,
            Matrix().apply {
                postRotate(degrees)
            },
            true
        )

        result.asImageBitmap()
    } catch (e: IOException) {
        null
    }
}