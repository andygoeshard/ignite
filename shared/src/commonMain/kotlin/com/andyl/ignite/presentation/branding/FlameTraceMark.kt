// Generado automaticamente por tools/svg_to_compose.py desde logo.svg.
// No editar a mano: regenerar con el script.
package com.andyl.ignite.presentation.branding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val VIEW_W = 674f
private const val VIEW_H = 1024f

private val D0_0 = "0 314 961.878 2 314.001 951.4 325.071 908.205 331.45 893.79 2 332.251 891.98 334.998 885.55 337.555 879.5 2 345.205 861.402 361.643 829.465 371.865 812.84 2 372.764 811.377 375.024 807.552 376.887 804.34 2 380.184 798.654 402.722 764.995 407.909 758.012 2 425.347 734.533 453.142 700.495 483.046 666 2 496.712 650.236 508.66 635.485 516.661 624.5 2 523.843 614.64 534 600.002 534 599.512 2 534 599.286 535.3 597.165 536.889 594.8 2 538.478 592.435 540.673 588.925 541.766 587 2 542.86 585.075 545.29 580.8 547.166 577.5 2 554.609 564.406 564.766 541.439 569.723 526.5 2 574.663 511.609 579.499 489.617 581.041 475.035 2 581.65 469.279 582.38 464.195 582.663 463.736 2 584.044 461.501 587.123 466.851 597.202 489 2 615.432 529.062 626.049 579.333 625.973 625.228 2 625.924 654.556 622.88 678.533 615.466 708 2 598.786 774.285 554.756 837.693 493.5 883.641 2 479.459 894.173 452.566 912 450.719 912 2 450.457 912 447.69 913.537 444.57 915.416 2 423.537 928.081 375.624 948.386 347 956.764 2 342.875 957.971 335.675 960.084 331 961.458 2 326.325 962.833 320.587 964.249 318.25 964.606 1 314 965.256 1 314 961.878 3 0 280 962.513 2 239.844 951.176 209.088 935.831 172 908.628 2 135.716 882.016 102.372 845.75 79.477 808 2 55.3 768.136 40.999 728.424 34.821 684 2 32.767 669.23 33.077 625.227 35.327 612 2 41.042 578.415 49.769 552.023 65.214 521.62 2 83.477 485.667 119.065 435.347 153 397.493 2 176.069 371.759 176.79 371 178.179 371 2 179.369 371 179.187 373.685 176.559 395 2 174.648 410.494 174.629 420.789 176.479 437.5 2 178.757 458.073 180.54 466.742 186.561 486.5 2 191.92 504.084 198.198 518.302 209.964 539.5 2 215.675 549.789 231.633 573.492 242.822 588.307 2 248.718 596.113 254.208 603.453 255.021 604.618 2 271.355 628.015 273.964 632.281 285.534 654.5 2 315.21 711.494 324.438 781.079 312.388 857 2 309.026 878.185 302.704 906.76 297.455 924.5 2 291.059 946.117 285.87 962.52 285.246 963.096 2 284.835 963.474 282.475 963.212 280 962.513 3 0 342.539 810.75 2 342.32 810.062 341.912 798.025 341.633 784 2 341.146 759.479 340.573 753.523 336.054 726 2 330.81 694.06 314.962 653.442 295.266 621.46 2 292.569 617.082 289.719 612.4 288.932 611.055 2 287.067 607.871 273.945 589.352 267.524 580.842 2 264.761 577.18 258.916 569.08 254.536 562.842 2 250.155 556.604 245.093 549.654 243.286 547.397 2 241.479 545.14 240 543.012 240 542.666 2 240 542.321 238.425 539.577 236.5 536.567 2 234.575 533.558 233 530.857 233 530.566 2 233 530.274 231.238 527.156 229.084 523.637 2 224.61 516.327 221.483 509.716 215.778 495.5 2 211.018 483.639 210.489 481.998 207.949 471.25 2 206.877 466.712 205.068 459.062 203.928 454.25 2 199.854 437.049 200.175 399.704 204.58 378.205 2 207.76 362.688 216.679 338.349 224.219 324.612 2 226.299 320.823 228 317.489 228 317.204 2 228 316.269 240.265 296.627 244.179 291.293 2 246.28 288.429 248 285.857 248 285.578 2 248 285.299 249.238 283.314 250.75 281.167 2 280.59 238.81 297.255 208.337 307.443 177.5 2 318.498 144.042 320.693 109.39 313.514 81.675 2 311.761 74.905 311.52 72.738 312.483 72.368 2 316.204 70.94 345.96 92.952 362 108.998 2 392.96 139.968 412.248 178.692 419.031 223.5 2 428.613 286.789 414.605 351.265 378.004 412.337 2 369.316 426.833 364.893 432.67 363.328 431.702 2 361.705 430.7 347.709 409.357 342.599 400.093 2 327.427 372.59 317.918 343.062 314.962 314.278 2 312.924 294.433 314.71 258.118 318.64 239.5 2 318.988 237.85 318.985 236.765 318.632 237.088 2 317.088 238.504 310.832 265.566 309.52 276.5 2 305.169 312.776 307.106 335.149 317.589 369.689 2 325.453 395.599 341.624 425.616 363.011 454 2 366.119 458.125 369.525 462.677 370.581 464.115 2 371.636 465.553 374.997 470.053 378.048 474.115 2 392.34 493.138 401.196 507.236 409.927 524.861 2 418.234 541.63 425.679 562.992 428.969 579.5 2 430.679 588.084 433.061 618.851 432.556 625.837 1 432.074 632.5 1 433.619 626 2 434.746 621.256 435.199 613.423 435.295 597 2 435.466 567.843 433.399 555.203 424.34 530 2 419.914 517.685 408.29 494.746 401.133 484.201 2 398.035 479.637 394.557 474.33 393.404 472.408 2 392.251 470.485 389.964 467.47 388.322 465.706 2 383.425 460.448 381 456.846 381 454.828 2 381 453.781 383.867 448.78 387.372 443.713 2 401.645 423.077 420.118 389.288 429.313 367 2 438.475 344.793 446.216 318.273 450.212 295.403 2 452.226 283.871 452.468 279.154 452.483 251 2 452.497 224.615 452.216 218.224 450.75 211.643 2 448.989 203.737 448.5 198 449.586 198 2 451.936 198 480.313 226.872 488.762 237.859 2 497.29 248.949 500.118 252.866 505.464 261 2 508.898 266.225 512.959 272.75 514.487 275.5 2 521.779 288.617 527.183 299.242 530.51 307 2 532.515 311.675 534.748 316.85 535.473 318.5 2 536.742 321.389 543.09 340.114 546.335 350.54 2 549.47 360.614 554.064 383.424 556.009 398.573 2 558.746 419.886 558.733 449.212 555.978 470.668 2 554.867 479.327 553.527 488.006 553.002 489.956 2 552.476 491.905 551.079 497.55 549.897 502.5 2 543.296 530.132 528.451 562.737 508.94 592.46 2 504.232 599.632 499.731 606.175 498.938 607 2 498.145 607.825 496.262 610.3 494.752 612.5 2 487.654 622.845 461.741 654.435 433.669 686.966 2 420.814 701.861 394.404 735.43 381.748 752.96 2 375.486 761.633 357.338 789.544 348.604 803.934 2 345.911 808.37 343.535 812 343.323 812 2 343.111 812 342.758 811.438 342.539 810.75 3"

private val TRACED: List<Pair<Color, List<String>>> = listOf(
    Color(0xFFB2EB63) to listOf(D0_0),
)
private val GRAD_TOP = Color(0xFFB2EB63)
private val GRAD_TOP_HOT = Color(0xFFC9F192)
private val GRAD_BOTTOM = Color(0xFF083B2E)
private val GRAD_START = Offset(337f, 0f)
private val GRAD_END = Offset(337f, 1024f)


// opcode 0=moveTo(2), 1=lineTo(2), 2=cubicTo(6), 3=close
private fun parseChunks(chunks: List<String>): Path {
    val p = Path()
    for (c in chunks) {
        val d = c.split(" ")
        var i = 0
        while (i < d.size) {
            when (d[i].toInt()) {
                0 -> {
                    p.moveTo(d[i + 1].toFloat(), d[i + 2].toFloat()); i += 3
                }
                1 -> {
                    p.lineTo(d[i + 1].toFloat(), d[i + 2].toFloat()); i += 3
                }
                2 -> {
                    p.cubicTo(
                        d[i + 1].toFloat(), d[i + 2].toFloat(),
                        d[i + 3].toFloat(), d[i + 4].toFloat(),
                        d[i + 5].toFloat(), d[i + 6].toFloat(),
                    )
                    i += 7
                }
                else -> {
                    p.close(); i += 1
                }
            }
        }
    }
    return p
}

private val CACHE: List<Path> by lazy { TRACED.map { (_, chunks) -> parseChunks(chunks) } }

@Composable
fun FlameTraceMark(
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    animate: Boolean = true,
) {
    if (!animate) {
        Canvas(modifier = modifier.size(size)) { drawFlame(GRAD_TOP, 1f, null) }
        return
    }
    val transition = rememberInfiniteTransition(label = "flame")
    val breathe by transition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame-breathe",
    )
    val sweep by transition.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
        ),
        label = "flame-sweep",
    )
    Canvas(modifier = modifier.size(size)) {
        val glow = ((breathe - 0.985f) / 0.035f).coerceIn(0f, 1f)
        drawFlame(mixHot(GRAD_TOP, GRAD_TOP_HOT, glow), breathe, VIEW_H * sweep)
    }
}

private fun mixHot(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f,
)

private fun DrawScope.drawFlame(top: Color, breathe: Float, sweepY: Float?) {
    val s = minOf(size.width / VIEW_W, size.height / VIEW_H)
    val dx = (size.width - VIEW_W * s) / 2f
    val dy = (size.height - VIEW_H * s) / 2f
    val brush = Brush.linearGradient(
        0f to top,
        1f to GRAD_BOTTOM,
        start = GRAD_START,
        end = GRAD_END,
    )
    // Respira anclada a la base: se estira hacia arriba y afina un poco
    val grow = breathe - 1f
    val kx = s * (1f - grow * 0.45f)
    val ky = s * (1f + grow)
    // Compensa la traslacion para que el pie de la llama quede fijo
    val ax = dx + (s - kx) * (VIEW_W / 2f)
    val ay = dy + (s - ky) * VIEW_H
    withTransform({
        translate(ax, ay)
        scale(kx, ky, pivot = Offset.Zero)
    }) {
        for (i in CACHE.indices) {
            drawPath(CACHE[i], brush)
        }
        if (sweepY != null) {
            val half = VIEW_H * 0.16f
            val sheen = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to Color.White.copy(alpha = 0.15f),
                1f to Color.Transparent,
                start = Offset(0f, sweepY - half),
                end = Offset(0f, sweepY + half),
            )
            for (i in CACHE.indices) drawPath(CACHE[i], sheen)
        }
    }
}
