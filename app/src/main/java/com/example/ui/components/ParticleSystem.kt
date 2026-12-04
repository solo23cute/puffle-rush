package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class HollowBiome(
    val label: String,
    val ambienceLabel: String,
    val skyTintHex: String,
    val particleColors: List<Long>
) {
    LOLLIPOP_MEADOWS(
        "Lollipop Meadows",
        "Sweet breeze & candy bees",
        "#1E113A",
        listOf(0xFFF472B6, 0xFF38BDF8, 0xFFFDE047, 0xFFFCA5A5)
    ),
    CHOCOLATE_FOREST(
        "Chocolate Forest",
        "Cocoa leaves & warm drips",
        "#251512",
        listOf(0xFFD97706, 0xFFFBBF24, 0xFF92400E, 0xFFFDE68A)
    ),
    NEON_SWAMPS(
        "Neon Swamp",
        "Reactor hum & bubbling fizz",
        "#09221C",
        listOf(0xFF22C55E, 0xFF4ADE80, 0xFFA3E635, 0xFF2DD4BF)
    ),
    CRYSTAL_CANYON(
        "Crystal Canyon",
        "Crystal ringing & cave wind",
        "#13193E",
        listOf(0xFF67E8F9, 0xFFE879F9, 0xFFF8FAFC, 0xFF38BDF8)
    ),
    RAINBOW_HIGHLANDS(
        "Rainbow Highlands",
        "Floating falls & prism mist",
        "#211246",
        listOf(0xFFF472B6, 0xFFFDE047, 0xFF34D399, 0xFF38BDF8)
    ),
    FROSTING_PEAKS(
        "Frosting Peaks",
        "Peppermint wind & snow",
        "#0F223D",
        listOf(0xFFE0F2FE, 0xFF7DD3FC, 0xFFF9A8D4, 0xFFFFFFFF)
    ),
    MOLTEN_FUDGE_VOLCANO(
        "Fudge Volcano",
        "Lava caramel & ember pops",
        "#2F1014",
        listOf(0xFFFB7185, 0xFFF59E0B, 0xFFEF4444, 0xFFFDE047)
    ),
    MARSHMALLOW_SKYLANDS(
        "Skylands",
        "Whipped cream cloud chimes",
        "#1E1B4B",
        listOf(0xFFF8FAFC, 0xFFE9D5FF, 0xFFFDE68A, 0xFF93C5FD)
    ),
    COSMIC_EXPANSE(
        "Cosmic Expanse",
        "Deep space hum & stardust",
        "#0B081D",
        listOf(0xFFA855F7, 0xFF38BDF8, 0xFFFDE047, 0xFFF472B6)
    ),
    CANDY_CANE_CAVERNS(
        "Candy Cane Caverns",
        "Mint dripstone & peppermint echoes",
        "#1A1026",
        listOf(0xFFFB7185, 0xFFF8FAFC, 0xFF34D399, 0xFFF9A8D4)
    ),
    AURORA_TUNDRA(
        "Aurora Tundra",
        "Solar wind & frozen fireflies",
        "#081A2E",
        listOf(0xFF5EEAD4, 0xFFA3E635, 0xFF818CF8, 0xFFF0F9FF)
    ),
    BUBBLEGUM_BAYOU(
        "Bubblegum Bayou",
        "Sticky swamp pops & pink mist",
        "#241029",
        listOf(0xFFF472B6, 0xFFC084FC, 0xFFFDE047, 0xFF22D3EE)
    ),
    OBSIDIAN_OASIS(
        "Obsidian Oasis",
        "Glass dunes & volcanic shimmer",
        "#101018",
        listOf(0xFF1E293B, 0xFFF97316, 0xFFFACC15, 0xFF38BDF8)
    ),
    STARLIGHT_SUMMIT(
        "Starlight Summit",
        "Rose aurora & comet chimes",
        "#082F3A",
        listOf(0xFFFB7185, 0xFF5EEAD4, 0xFFFDE68A, 0xFFE0F2FE)
    )
}

/**
 * The one season coin rule: care awards and the care-button preview both call this,
 * so the number on the button always matches the coins the player receives.
 */
fun HollowSeason.careCoinReward(base: Long): Long = when (this) {
    HollowSeason.CANDY_SUMMER -> (base * 1.25f).toLong().coerceAtLeast(base + 4L)
    HollowSeason.FROSTBITE_WINTER -> base + 3L
    else -> base
}

enum class HollowSeason(val label: String, val bonusDesc: String) {
    SPRING_FROSTING("Spring Frosting", "Flowers bloom & eggs warm fast"),
    CANDY_SUMMER("Candy Summer", "+25% Care Coin bonus"),
    CARAMEL_AUTUMN("Caramel Autumn", "+25% Research Point bonus"),
    FROSTBITE_WINTER("Frostbite Winter", "Ice & Cosmic aura surge")
}

enum class HollowWeather(val label: String, val desc: String) {
    CLEAR("Aurora Breeze", "Gentle ambient biome sparkles"),
    CANDY_RAIN("Candy Rain", "Falling rainbow candy drops"),
    CHOCOLATE_RAIN("Chocolate Rain", "Sweet cocoa droplet shower"),
    CRYSTAL_TEMPEST("Crystal Tempest", "Swirling prism crystal shards"),
    NEON_STORM("Neon Storm", "Electric green lightning & mist"),
    ATOMIC_CANDY_STORM("Atomic Candy Storm", "Radioactive candy & reactor sparks"),
    STARFALL_NIGHT("Starfall Night", "Shooting stars & constellation bursts")
}

enum class BurstStyle {
    SPARKLE_CLICK,
    RAINBOW_VORTEX,
    FIREWORKS,
    AURORA_CELEBRATION,
    CREATOR_STORM,
    SUGAR_NOVA,
    GAMMA_PULSE,
    FROST_BLAST
}

data class ParticleBurstEvent(
    val style: BurstStyle,
    val normX: Float = 0.5f,
    val normY: Float = 0.4f
)

object ParticleBus {
    /** Accessibility: reduce-motion disables burst celebration without touching game logic. */
    var motionEnabled: Boolean = true

    private val _bursts = MutableSharedFlow<ParticleBurstEvent>(extraBufferCapacity = 24)
    val bursts = _bursts.asSharedFlow()

    fun emit(style: BurstStyle, normX: Float = 0.5f, normY: Float = 0.42f) {
        if (!motionEnabled) return
        _bursts.tryEmit(ParticleBurstEvent(style, normX, normY))
    }
}

private enum class ParticleShape { DOT, DIAMOND, STAR, RING }

private data class LiveParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var color: Color,
    var life: Float,
    var maxLife: Float,
    var rotation: Float,
    var shape: ParticleShape
)

@Composable
fun WorldParticleOverlay(
    biome: HollowBiome,
    weather: HollowWeather,
    rarityTierLabel: String,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableStateListOf<LiveParticle>() }
    val shockwaves = remember { mutableStateListOf<Pair<Offset, Float>>() }
    var flashAlpha by remember { mutableLongStateOf(0L) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }
    var spawnAccumulator by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        ParticleBus.bursts.collect { event ->
            val rng = Random.Default
            val count = when (event.style) {
                BurstStyle.SPARKLE_CLICK -> 14
                BurstStyle.RAINBOW_VORTEX -> 36
                BurstStyle.FIREWORKS -> 48
                BurstStyle.AURORA_CELEBRATION -> 56
                BurstStyle.CREATOR_STORM -> 72
                BurstStyle.SUGAR_NOVA -> 42
                BurstStyle.GAMMA_PULSE -> 32
                BurstStyle.FROST_BLAST -> 32
            }
            val palette = when (event.style) {
                BurstStyle.GAMMA_PULSE -> listOf(Color(0xFF22C55E), Color(0xFFA3E635), Color(0xFF2DD4BF))
                BurstStyle.FROST_BLAST -> listOf(Color(0xFF67E8F9), Color(0xFFE0F2FE), Color(0xFF38BDF8))
                else -> listOf(
                    Color(0xFF38BDF8),
                    Color(0xFFFB7185),
                    Color(0xFFFDE047),
                    Color(0xFFA855F7),
                    Color(0xFF34D399)
                )
            }
            for (i in 0 until count) {
                val angle = (i.toFloat() / count) * 2f * PI.toFloat() + rng.nextFloat() * 0.4f
                val speed = when (event.style) {
                    BurstStyle.SPARKLE_CLICK -> 90f + rng.nextFloat() * 140f
                    BurstStyle.CREATOR_STORM -> 140f + rng.nextFloat() * 340f
                    else -> 110f + rng.nextFloat() * 260f
                }
                val shape = when {
                    event.style == BurstStyle.CREATOR_STORM || i % 3 == 0 -> ParticleShape.STAR
                    i % 2 == 0 -> ParticleShape.DIAMOND
                    else -> ParticleShape.DOT
                }
                particles.add(
                    LiveParticle(
                        x = event.normX,
                        y = event.normY,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed,
                        radius = 4f + rng.nextFloat() * 6f,
                        color = palette[i % palette.size],
                        life = 0f,
                        maxLife = if (event.style == BurstStyle.SPARKLE_CLICK) 0.55f else 1.15f,
                        rotation = rng.nextFloat() * 360f,
                        shape = shape
                    )
                )
            }
            if (event.style in listOf(BurstStyle.RAINBOW_VORTEX, BurstStyle.FIREWORKS, BurstStyle.CREATOR_STORM, BurstStyle.SUGAR_NOVA)) {
                shockwaves.add(Offset(event.normX, event.normY) to 0.01f)
            }
            if (particles.size > 160) {
                particles.removeRange(0, particles.size - 160)
            }
        }
    }

    LaunchedEffect(biome, weather, rarityTierLabel) {
        while (true) {
            withFrameNanos { nanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastFrameNanos = nanos

                // Ambient Biome & Weather Spawner
                spawnAccumulator += (dt * 1000).toLong()
                val spawnInterval = when (weather) {
                    HollowWeather.CLEAR -> 160L
                    HollowWeather.STARFALL_NIGHT -> 110L
                    else -> 65L
                }
                if (spawnAccumulator >= spawnInterval && particles.size < 130) {
                    spawnAccumulator = 0L
                    val rng = Random.Default
                    val biomeColors = biome.particleColors.map { Color(it) }
                    val isRain = weather in listOf(
                        HollowWeather.CANDY_RAIN,
                        HollowWeather.CHOCOLATE_RAIN,
                        HollowWeather.CRYSTAL_TEMPEST,
                        HollowWeather.ATOMIC_CANDY_STORM
                    )
                    val isStarfall = weather == HollowWeather.STARFALL_NIGHT
                    val pColor = when (weather) {
                        HollowWeather.CHOCOLATE_RAIN -> Color(0xFFD97706)
                        HollowWeather.NEON_STORM -> Color(0xFF22C55E)
                        HollowWeather.ATOMIC_CANDY_STORM -> if (rng.nextBoolean()) Color(0xFF4ADE80) else Color(0xFFF472B6)
                        HollowWeather.CRYSTAL_TEMPEST -> Color(0xFF67E8F9)
                        HollowWeather.STARFALL_NIGHT -> Color(0xFFFDE047)
                        else -> biomeColors.random(rng)
                    }
                    particles.add(
                        LiveParticle(
                            x = rng.nextFloat(),
                            y = if (isRain || isStarfall) -0.02f else 0.1f + rng.nextFloat() * 0.85f,
                            vx = when {
                                isStarfall -> 190f + rng.nextFloat() * 140f
                                weather == HollowWeather.CRYSTAL_TEMPEST -> -120f + rng.nextFloat() * 60f
                                else -> -25f + rng.nextFloat() * 50f
                            },
                            vy = when {
                                isRain -> 210f + rng.nextFloat() * 160f
                                isStarfall -> 230f + rng.nextFloat() * 140f
                                else -> -35f - rng.nextFloat() * 35f
                            },
                            radius = 3.5f + rng.nextFloat() * 4.5f,
                            color = pColor,
                            life = 0f,
                            maxLife = 2.4f,
                            rotation = rng.nextFloat() * 360f,
                            shape = when {
                                isStarfall || rarityTierLabel in listOf("Mythic", "Creator-Class") -> ParticleShape.STAR
                                weather == HollowWeather.CRYSTAL_TEMPEST -> ParticleShape.DIAMOND
                                else -> ParticleShape.DOT
                            }
                        )
                    )
                }

                // Neon / Atomic storm occasional flash
                if ((weather == HollowWeather.NEON_STORM || weather == HollowWeather.ATOMIC_CANDY_STORM) && Random.nextFloat() < 0.008f) {
                    flashAlpha = 100L
                } else if (flashAlpha > 0L) {
                    flashAlpha = (flashAlpha - 6L).coerceAtLeast(0L)
                }

                // Step particles (note: normalized positions updated using rough 400x800 ref scale)
                val iter = particles.listIterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.life += dt
                    if (p.life >= p.maxLife) {
                        iter.remove()
                    } else {
                        p.x += (p.vx * dt) / 420f
                        p.y += (p.vy * dt) / 820f
                        p.rotation += 90f * dt
                    }
                }

                // Step shockwaves
                for (i in shockwaves.indices.reversed()) {
                    val (pos, prog) = shockwaves[i]
                    val next = prog + dt * 1.6f
                    if (next >= 1f) shockwaves.removeAt(i)
                    else shockwaves[i] = pos to next
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (flashAlpha > 0L) {
            drawRect(Color(0xFF4ADE80).copy(alpha = (flashAlpha / 255f) * 0.25f))
        }

        shockwaves.forEach { (normPos, prog) ->
            val center = Offset(normPos.x * size.width, normPos.y * size.height)
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = (1f - prog) * 0.65f),
                radius = prog * size.minDimension * 0.65f,
                center = center,
                style = Stroke(width = (1f - prog) * 8f + 2f)
            )
        }

        particles.forEach { p ->
            val alpha = (1f - (p.life / p.maxLife)).coerceIn(0f, 1f) * 0.85f
            val px = p.x * size.width
            val py = p.y * size.height
            val c = p.color.copy(alpha = alpha)

            when (p.shape) {
                ParticleShape.DOT -> drawCircle(c, p.radius, Offset(px, py))
                ParticleShape.DIAMOND -> {
                    rotate(p.rotation, Offset(px, py)) {
                        drawRect(
                            color = c,
                            topLeft = Offset(px - p.radius, py - p.radius),
                            size = Size(p.radius * 2f, p.radius * 2f)
                        )
                    }
                }
                ParticleShape.STAR -> {
                    rotate(p.rotation, Offset(px, py)) {
                        val r = p.radius * 1.4f
                        val star = Path().apply {
                            moveTo(px, py - r)
                            lineTo(px + r * 0.35f, py - r * 0.35f)
                            lineTo(px + r, py)
                            lineTo(px + r * 0.35f, py + r * 0.35f)
                            lineTo(px, py + r)
                            lineTo(px - r * 0.35f, py + r * 0.35f)
                            lineTo(px - r, py)
                            lineTo(px - r * 0.35f, py - r * 0.35f)
                            close()
                        }
                        drawPath(star, color = c)
                    }
                }
                ParticleShape.RING -> drawCircle(c, p.radius * 1.4f, Offset(px, py), style = Stroke(width = 2f))
            }
        }
    }
}
