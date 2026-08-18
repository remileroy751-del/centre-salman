package com.salmanalfarissy.centre.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hachage de mot de passe avec PBKDF2-HMAC-SHA256 (sel aléatoire + itérations élevées).
 * Recommandé plutôt qu'un simple SHA-256 pour résister aux attaques par force brute.
 */
object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256

    fun genererSel(): String {
        val sel = ByteArray(16)
        SecureRandom().nextBytes(sel)
        return sel.joinToString("") { "%02x".format(it) }
    }

    fun hacher(motDePasse: String, selHex: String): String {
        val sel = hexVersOctets(selHex)
        val spec = PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun verifier(motDePasseSaisi: String, selHex: String, hashAttendu: String): Boolean {
        val calcule = hacher(motDePasseSaisi, selHex)
        return MessageDigest.isEqual(calcule.toByteArray(), hashAttendu.toByteArray())
    }

    private fun hexVersOctets(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i -> ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte() }

    /** Génère un code d'accès lisible et unique, ex: SAF-7K2Q9X */
    fun genererCodeAcces(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // sans caractères ambigus (0/O, 1/I)
        val code = (1..6).map { alphabet[SecureRandom().nextInt(alphabet.length)] }.joinToString("")
        return "SAF-$code"
    }
}
