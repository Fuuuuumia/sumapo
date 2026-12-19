package com.bitrice.sumapo.pointer
data class DisplacementMapper(
    val dx: Float,
    val dy: Float
) {
    operator fun plus(other: DisplacementMapper) = DisplacementMapper(dx + other.dx, dy + other.dy)
    operator fun times(k: Float) = DisplacementMapper(dx * k, dy * k)
    companion object { val ZERO = DisplacementMapper(0f, 0f) }
}