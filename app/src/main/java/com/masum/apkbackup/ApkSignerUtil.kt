package com.masum.apkbackup

import android.content.Context
import com.android.apksig.ApkSigner
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.Date

object ApkSignerUtil {

    private const val STORE_PASS = "apkbackup"
    private const val ALIAS = "apkbackup"

    fun sign(context: Context, input: File, output: File) {
        val keyStoreFile = File(context.filesDir, "backup.keystore")
        if (!keyStoreFile.exists()) {
            createKeyStore(keyStoreFile)
        }

        val ks = KeyStore.getInstance("PKCS12")
        keyStoreFile.inputStream().use { ks.load(it, STORE_PASS.toCharArray()) }
        val key = ks.getKey(ALIAS, STORE_PASS.toCharArray()) as PrivateKey
        val cert = ks.getCertificate(ALIAS) as X509Certificate

        val signerConfig = ApkSigner.SignerConfig.Builder(
            "APKBACKUP", key, listOf(cert)
        ).build()

        val signer = ApkSigner.Builder(listOf(signerConfig))
            .setInputApk(input)
            .setOutputApk(output)
            .setV1SigningEnabled(true)
            .setV2SigningEnabled(true)
            .build()
        signer.sign()
    }

    private fun createKeyStore(file: File) {
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(2048)
        val keyPair = kpg.generateKeyPair()

        val now = System.currentTimeMillis()
        val notBefore = Date(now - 86400000L)
        val notAfter = Date(now + 3650L * 86400000L)
        val dn = X500Name("CN=APK Backup, O=APKBackup, C=BD")
        val serial = BigInteger.valueOf(now)

        val builder = JcaX509v3CertificateBuilder(
            dn, serial, notBefore, notAfter, dn, keyPair.public
        )
        val contentSigner = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
        val certHolder = builder.build(contentSigner)
        val cert = JcaX509CertificateConverter().getCertificate(certHolder)

        val ks = KeyStore.getInstance("PKCS12")
        ks.load(null, null)
        ks.setKeyEntry(ALIAS, keyPair.private, STORE_PASS.toCharArray(), arrayOf(cert))
        file.outputStream().use { ks.store(it, STORE_PASS.toCharArray()) }
    }
}
