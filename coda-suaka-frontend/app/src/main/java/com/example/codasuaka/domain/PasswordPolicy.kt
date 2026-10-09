package com.example.codasuaka.domain

/**
 * Kebijakan kredensial yang berlaku untuk seluruh akun (owner & karyawan).
 *
 * Dijadikan satu sumber kebenaran agar validasi di UI/ViewModel (mis.
 * pembuatan karyawan) dan di use case (pendaftaran owner) tidak berbeda.
 */
object PasswordPolicy {
    /** Panjang minimal password untuk semua akun. */
    const val MIN_LENGTH = 8

    /** Pesan validasi standar. */
    val REQUIRED_MESSAGE: String = "Password minimal $MIN_LENGTH karakter."
}
