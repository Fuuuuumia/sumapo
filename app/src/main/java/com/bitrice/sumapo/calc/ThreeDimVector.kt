package com.bitrice.sumapo.calc

import kotlin.math.sqrt

data class ThreeDimVector(
    val x: Double,
    val y: Double,
    val z: Double
) {
    operator fun plus(v: ThreeDimVector) = ThreeDimVector(x + v.x, y + v.y, z + v.z)
    operator fun minus(v: ThreeDimVector) = ThreeDimVector(x - v.x, y - v.y, z - v.z)
    operator fun unaryMinus() = ThreeDimVector(-x, -y, -z)
    operator fun times(k: Double) = ThreeDimVector(x * k, y * k, z * k)
    operator fun div(k: Double) = ThreeDimVector(x / k, y / k, z / k)
    fun dot(v: ThreeDimVector): Double = x * v.x + y * v.y + z * v.z
    fun cross(v: ThreeDimVector): ThreeDimVector = ThreeDimVector(y * v.z - z * v.y, z * v.x - z * v.y, x * v.y - y * v.x)
    fun norm(): Double = sqrt(dot(this))

    fun normalized(): ThreeDimVector {
        val n = norm()
        return if (n > 1e-12) this / n else ZERO
    }

    fun toArray(): DoubleArray = doubleArrayOf(x, y, z)

    fun isFinite(): Boolean = x.isFinite() && y.isFinite() && z.isFinite()

    companion object {
        val ZERO = ThreeDimVector(0.0, 0.0, 0.0)
        val UNIT_X = ThreeDimVector(1.0, 0.0, 0.0)
        val UNIT_Y = ThreeDimVector(0.0, 1.0, 0.0)
        val UNIT_Z = ThreeDimVector(0.0, 0.0, 1.0)

        fun fromArray(v: FloatArray) = ThreeDimVector(v[0].toDouble(), v[1].toDouble(), v[2].toDouble())

    }

}