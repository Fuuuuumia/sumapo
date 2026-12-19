package com.bitrice.sumapo.calc

import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.sqrt

data class Quaternion (
    val x: Double,
    val y: Double,
    val z: Double,
    val w: Double
) {
    /* 回転の合成 */
    operator fun times(q: Quaternion): Quaternion {
        return Quaternion(
            x = (w * q.x) + (x * q.w) + (y * q.z) - (z * q.y),
            y = (w * q.y) - (x * q.z) + (y * q.w) + (z * q.x),
            z = (w * q.z) + (x * q.y) - (y * q.x) + (z * q.w),
            w = (w * q.w) - (x * q.x) - (y * q.y) - (z * q.z)
        )
    }

    fun norm(): Double = sqrt(x * x + y * y + z * z + w * w)

    fun normalized(): Quaternion {
        val n = norm()
        require(n.isFinite() && n > 1e-12)
        return Quaternion(
            x / n,
            y / n,
            z / n,
            w / n
        )
    }

    fun combine(): Quaternion = Quaternion(-x, -y, -z, -w)

    fun rotate(v: ThreeDimVector): ThreeDimVector {
        val v3= ThreeDimVector(x, y, z)
        val t = v3.cross(v) * 2.0
        return v + t * w + v3.cross(t)
    }

    fun toRotationMatrix(): DoubleArray {
        val q = normalized()

        val x = q.x
        val y = q.y
        val z = q.z
        val w = q.w

        return doubleArrayOf(
            1.0 - 2.0 * (y * y + z * z),
            2.0 * (x * y - z * w),
            2.0 * (x * z + y * w),
            2.0 * (x * y + z * w),
            1.0 - 2.0 * (x * x + z * z),
            2.0 * (y * z - x * w),
            2.0 * (x * z - y * w),
            2.0 * (y * z + x * w),
            1.0 - 2.0 * (x * x + y * y)
        )
    }

    companion object {
        val IDENTITY = Quaternion(0.0, 0.0, 0.0, 1.0)
        fun fromRotationVector(v: ThreeDimVector): Quaternion {
            val theta = v.norm()
            if (theta < 1e-8) {
                return Quaternion(
                    v.x / 2.0,
                    v.y / 2.0,
                    v.z / 2.0,
                    1.0
                ).normalized()
            }

            val axis = v / theta
            val s = sin(theta / 2.0)

            return Quaternion (
                axis.x * s,
                axis.y * s,
                axis.z * s,
                cos(theta / 2.0)
            )
        }

        fun integrateOmega(
            omega: ThreeDimVector,
            dt: Double
        ): Quaternion {
            return fromRotationVector(omega * dt)
        }

        fun fromTwoVectors(
            from: ThreeDimVector,
            to: ThreeDimVector
        ): Quaternion {
            val a = from.normalized()
            val b = to.normalized()
            require(a.norm() > 0.0 && b.norm() > 0.0)
            val dot = a.dot(b).coerceIn(-1.0, 1.0)

            if (dot > 1.0 - 1e-10) {
                return IDENTITY
            }
            if (dot < -1.0 + 1e-10) {

                val reference = if (abs(a.x) < 0.9) ThreeDimVector.UNIT_X else ThreeDimVector.UNIT_Y

                val axis = a.cross(reference).normalized()

                return Quaternion (
                    axis.x,
                    axis.y,
                    axis.z,
                    0.0
                )
            }

            val cross = a.cross(b)

            return Quaternion(
                cross.x,
                cross.y,
                cross.z,
                1.0 + dot
            ).normalized()
        }
    }
}