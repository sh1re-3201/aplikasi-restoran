package com.kuliah.app.data

object ApiConfig {
    /**
     * Alamat dasar API restoran dosen sesuai Panduan Bagian 1
     * (disimpan terpusat pada satu konfigurasi).
     */
    const val BASE_URL = "http://203.194.114.244/api_restoran/"
}

/**
 * Kredensial sesi disimpan hanya di memori (RAM) selama aplikasi berjalan.
 * toString() menyensor password agar tidak pernah bocor ke log.
 */
data class AuthSession(
    val username: String,
    val password: String
) {
    override fun toString(): String =
        "AuthSession(username=$username, password=***)"
}
