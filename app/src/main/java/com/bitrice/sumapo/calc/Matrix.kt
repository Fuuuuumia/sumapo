package com.bitrice.sumapo.calc

import kotlin.math.sqrt

typealias Mat = Array<DoubleArray>

object Matrix {

    fun zeros(rows: Int, cols: Int): Mat =
        Array(rows) { DoubleArray(cols) }

    fun identity(n: Int): Mat =
        Array(n) { i ->
            DoubleArray(n) { j ->
                if (i == j) 1.0 else 0.0
            }
        }

    fun add(a: Mat, b: Mat): Mat =
        Array(a.size) { i ->
            DoubleArray(a[i].size) { j ->
                a[i][j] + b[i][j]
            }
        }

    fun subtract(a: Mat, b: Mat): Mat =
        Array(a.size) { i ->
            DoubleArray(a[i].size) { j ->
                a[i][j] - b[i][j]
            }
        }

    fun scale(a: Mat, k: Double): Mat =
        Array(a.size) { i ->
            DoubleArray(a[i].size) { j ->
                a[i][j] * k
            }
        }

    fun transpose(a: Mat): Mat =
        Array(a[0].size) { i ->
            DoubleArray(a.size) { j ->
                a[j][i]
            }
        }

    fun multiply(a: Mat, b: Mat): Mat {
        require(a[0].size == b.size)

        val result = zeros(a.size, b[0].size)

        for (i in a.indices) {
            for (k in b.indices) {
                for (j in b[0].indices) {
                    result[i][j] += a[i][k] * b[k][j]
                }
            }
        }

        return result
    }

    // 歪対称行列
    fun skew(v: ThreeDimVector): Mat =
        arrayOf(
            doubleArrayOf(0.0, -v.z, v.y),
            doubleArrayOf(v.z, 0.0, -v.x),
            doubleArrayOf(-v.y, v.x, 0.0)
        )

    // 共分散行列の対称性を維持する
    fun symmetrize(a: Mat): Mat =
        scale(add(a, transpose(a)), 0.5)

    // 対称正定値行列 A に対する AX = B の求解
    fun solveSPD(a: Mat, b: Mat): Mat {
        val n = a.size
        val m = b[0].size

        require(a.all { it.size == n })
        require(b.size == n)

        val l = zeros(n, n)

        // A = L * L^T
        for (i in 0 until n) {
            for (j in 0..i) {
                var sum = a[i][j]

                for (k in 0 until j) {
                    sum -= l[i][k] * l[j][k]
                }

                l[i][j] =
                    if (i == j) {
                        require(sum.isFinite() && sum > 0.0) {
                            "Matrix is not positive definite"
                        }

                        sqrt(sum)
                    } else {
                        sum / l[j][j]
                    }
            }
        }

        // LY = B
        val y = zeros(n, m)

        for (col in 0 until m) {
            for (i in 0 until n) {
                var sum = b[i][col]

                for (k in 0 until i) {
                    sum -= l[i][k] * y[k][col]
                }

                y[i][col] = sum / l[i][i]
            }
        }

        // L^T X = Y
        val x = zeros(n, m)

        for (col in 0 until m) {
            for (i in n - 1 downTo 0) {
                var sum = y[i][col]

                for (k in i + 1 until n) {
                    sum -= l[k][i] * x[k][col]
                }

                x[i][col] = sum / l[i][i]
            }
        }

        return x
    }
}