package com.ace.coinrush

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import kotlin.math.sin

// Real sprite art for heroes and enemies, loaded from drawable-nodpi and always drawn
// with nearest-neighbour filtering so the pixels stay square.
object SpriteBank {
    private var appCtx: Context? = null
    private val cache = HashMap<Int, ImageBitmap?>()

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
    }

    fun image(res: Int): ImageBitmap? {
        if (cache.containsKey(res)) return cache[res]
        val ctx = appCtx ?: return null
        val img = try {
            val bmp = BitmapFactory.decodeResource(ctx.resources, res)
            bmp?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
        cache[res] = img
        return img
    }

    fun heroRes(id: String): Int = when (id) {
        "slime" -> R.drawable.hero_slime
        "shadow" -> R.drawable.hero_shadow
        "stone" -> R.drawable.hero_stone
        "ranger" -> R.drawable.hero_ranger
        "flame" -> R.drawable.hero_flame
        "wind" -> R.drawable.hero_wind
        "vamp" -> R.drawable.hero_vamp
        else -> R.drawable.hero_shadow
    }

    fun enemyRes(k: EnemyKind): Int = when (k) {
        EnemyKind.SLIME -> R.drawable.e_slime
        EnemyKind.BONE -> R.drawable.e_bone
        EnemyKind.WRAITH -> R.drawable.e_wraith
        EnemyKind.WARDEN -> R.drawable.e_warden
        EnemyKind.HOUND -> R.drawable.e_hound
        EnemyKind.COLOSSUS -> R.drawable.e_colossus
        EnemyKind.VINE -> R.drawable.e_vine
        EnemyKind.BOG -> R.drawable.e_bog
        EnemyKind.BEAST -> R.drawable.e_beast
        EnemyKind.ROOT_WARDEN -> R.drawable.e_root_warden
        EnemyKind.MARSH_HYDRA -> R.drawable.e_hydra
        EnemyKind.DROWNED_OVERLORD -> R.drawable.e_overlord
        EnemyKind.IMP -> R.drawable.e_imp
        EnemyKind.MAGMA_HOUND -> R.drawable.e_magma_hound
        EnemyKind.ASH_ARCHER -> R.drawable.e_ash_archer
        EnemyKind.EMBER_GOLEM -> R.drawable.e_ember_golem
        EnemyKind.TWIN_ASH -> R.drawable.e_twin_ash
        EnemyKind.MAGMA_TYRANT -> R.drawable.e_tyrant
        EnemyKind.FROST -> R.drawable.e_frost
        EnemyKind.ICE_GOLEM -> R.drawable.e_ice_golem
        EnemyKind.SNOW_STALKER -> R.drawable.e_snow_stalker
        EnemyKind.GLACIAL_SENTINEL -> R.drawable.e_glacial_sentinel
        EnemyKind.FROZEN_TWIN -> R.drawable.e_frozen_twin
        EnemyKind.WINTER_SOVEREIGN -> R.drawable.e_sovereign
        EnemyKind.SHADOW_KNIGHT -> R.drawable.e_shadow_knight
        EnemyKind.VOID_CASTER -> R.drawable.e_void_caster
        EnemyKind.NIGHT_HOUND -> R.drawable.e_night_hound
        EnemyKind.SHADOW_CHAMPION -> R.drawable.e_shadow_champion
        EnemyKind.CITADEL_KEEPER -> R.drawable.e_citadel_keeper
        EnemyKind.SHADOW_WARLORD -> R.drawable.e_shadow_warlord
        EnemyKind.VESPER -> R.drawable.e_vesper
        EnemyKind.FINAL -> R.drawable.e_final
        else -> 0
    }

    fun hasEnemySprite(k: EnemyKind): Boolean {
        val res = enemyRes(k)
        return res != 0 && image(res) != null
    }
}

// Compose's sub-rect drawImage wants integer destination bounds. This bridge takes the
// float bounds the renderer works in, keeps the subpixel position with a translate and
// only rounds the drawn size, so camera panning does not step.
fun DrawScope.drawImage(
    image: ImageBitmap,
    srcOffset: IntOffset,
    srcSize: IntSize,
    dstOffset: Offset,
    dstSize: Size,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    filterQuality: FilterQuality = FilterQuality.None
) {
    drawSpriteRect(image, srcOffset, srcSize, dstOffset, dstSize, alpha, colorFilter, filterQuality)
}

private fun DrawScope.drawSpriteRect(
    image: ImageBitmap,
    srcOffset: IntOffset,
    srcSize: IntSize,
    dstOffset: Offset,
    dstSize: Size,
    alpha: Float,
    colorFilter: ColorFilter?,
    filterQuality: FilterQuality
) {
    val w = dstSize.width.roundToInt().coerceAtLeast(1)
    val h = dstSize.height.roundToInt().coerceAtLeast(1)
    withTransform({ translate(dstOffset.x, dstOffset.y) }) {
        drawImage(
            image = image,
            srcOffset = srcOffset,
            srcSize = srcSize,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(w, h),
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = filterQuality
        )
    }
}

fun DrawScope.drawEnemySprite(eng: GameEngine, en: Enemy): Boolean {
    val k = en.kind
    val res = SpriteBank.enemyRes(k)
    if (res == 0) return false
    val img = SpriteBank.image(res) ?: return false
    val fly = k.ai == Ai.FLYER
    val cols: Int
    val rows: Int
    if (fly && img.height == 64 && img.width % 64 == 0) {
        cols = (img.width / 64).coerceAtLeast(1)
        rows = 2
    } else {
        cols = (img.width / img.height.coerceAtLeast(1)).coerceAtLeast(1)
        rows = 1
    }
    val cellW = img.width / cols
    val cellH = img.height / rows
    val total = cols * rows
    val tf = en.walkT * 7f + en.index * 1.7f
    val frame = ((tf.toInt() % total) + total) % total
    val col = frame % cols
    val row = frame / cols
    val bob = if (fly) floorTo(sin(eng.time * 6f + en.index) * 4f) else 0f
    val artScale = maxOf(k.h * 1.28f / cellH.toFloat(), 44f / cellH.toFloat())
    val drawW = cellW * artScale
    val drawH = cellH * artScale
    val left = en.x - drawW * 0.5f
    val top = if (fly) {
        (en.y - k.h * 0.5f + bob) - drawH * 0.5f
    } else {
        en.y - drawH * ((cellH - 2f) / cellH.toFloat())
    }
    pxShadow(en.x, en.y - 1f, drawW * 0.62f, 0.32f)
    val mirror = if (en.dir < 0) -1f else 1f
    withTransform({ scale(mirror, 1f, pivot = Offset(en.x, 0f)) }) {
        drawImage(
            image = img,
            srcOffset = IntOffset(col * cellW, row * cellH),
            srcSize = IntSize(cellW, cellH),
            dstOffset = Offset(left, top),
            dstSize = Size(drawW, drawH),
            filterQuality = FilterQuality.None
        )
        if (en.flash > 0f) {
            drawImage(
                image = img,
                srcOffset = IntOffset(col * cellW, row * cellH),
                srcSize = IntSize(cellW, cellH),
                dstOffset = Offset(left, top),
                dstSize = Size(drawW, drawH),
                alpha = en.flash.coerceIn(0f, 1f) * 0.8f,
                colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcIn),
                filterQuality = FilterQuality.None
            )
        }
    }
    return true
}

private fun floorTo(v: Float): Float {
    val i = v.toInt()
    return if (v < 0f && v != i.toFloat()) (i - 1).toFloat() else i.toFloat()
}

// The map banners and any other surface that wants a world behind it get the same
// three pixel layers as the game.
fun DrawScope.drawBackdrop(world: Int, camX: Float, viewW: Float, bh: Float, alpha: Float = 0.92f) {
    if (alpha < 1f) {
        pxBackdropLayers(world, camX, viewW, bh)
    } else {
        pxBackdropLayers(world, camX, viewW, bh)
    }
}

// Vesper portrait for the Quest Hub: one sprite frame, no painted body behind it.
fun DrawScope.drawVesperSprite(cx: Float, cy: Float, height: Float, flash: Float = 0f) {
    val img = SpriteBank.image(R.drawable.vesper_figure) ?: return
    val cell = 64
    val frame = if (flash > 0f) 14 + ((flash * 2f).toInt().coerceIn(0, 1)) else 0
    val side = height * 1.08f
    val feet = 58f / 64f
    drawImage(
        image = img,
        srcOffset = IntOffset((frame % 8) * cell, (frame / 8) * cell),
        srcSize = IntSize(cell, cell),
        dstOffset = Offset(cx - side * 0.5f, cy - side * feet),
        dstSize = Size(side, side),
        filterQuality = FilterQuality.None
    )
}
