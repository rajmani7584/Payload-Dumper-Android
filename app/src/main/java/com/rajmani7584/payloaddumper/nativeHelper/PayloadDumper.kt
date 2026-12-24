package com.rajmani7584.payloaddumper.nativeHelper

import androidx.annotation.Keep
import com.rajmani7584.payloaddumper.engine.chromeos_update_engine.UpdateMetadata
import com.rajmani7584.payloaddumper.model.BufSize
import com.rajmani7584.payloaddumper.model.PayloadType
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.nio.ByteBuffer

@Keep
object PayloadDumper {

    private external fun initSession(): Int
    private external fun openPayload(pType: Int, path: String, concurrency: Int, bufSize: Int): ByteArray
    private external fun fetchHeader(): String
//    private external fun fetchPartManifest(): ByteArray
//    private external fun hexDecode(bytes: ByteArray): String
//    private external fun hexEncode(hash: String): ByteArray
    private external fun fetchSignatures(): ByteArray
    private external fun fetchManifest(): ByteArray
    private external fun bindBuffer(taskCount: Int, address: ByteBuffer): Int
    private external fun dump(id: Int, out: String, verifyHash: Boolean): Int
    private external fun fetchDumpError(id: Int): String
    private external fun cancelDump(id: Int): Int
    private external fun calculateHash(path: String, bufSize: Int): String

    init {
        System.loadLibrary("payload_dumper")
    }

    fun init(): Result<Int> {
        try {
            val i = initSession()
            return Result.success(i)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun open(payloadType: PayloadType, concurrency: Int, bufSize: BufSize): Result<UpdateMetadata.DeltaArchiveManifest> {
        try {
            val b = openPayload(payloadType.getTypeInt(), payloadType.getPathString(), concurrency, bufSize.code * 1024)
            val manifest = UpdateMetadata.DeltaArchiveManifest.parseFrom(b)

            return Result.success(manifest)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun getHeader(): Result<String> {
        try {
            val h = fetchHeader()
            return Result.success(h)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun getManifestFull(): Result<UpdateMetadata.DeltaArchiveManifest> {
        try {
            val v = fetchManifest()
            val m = UpdateMetadata.DeltaArchiveManifest.parseFrom(v)
            return Result.success(m)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

//    fun getManifest(): Result<PartManifestOuterClass.PartManifest> {
//        try {
//            val b = fetchPartManifest()
//            val manifest = PartManifestOuterClass.PartManifest.parseFrom(b)
//
//            return Result.success(manifest)
//        } catch (e: Exception) {
//            return Result.failure(e)
//        }
//    }

//    fun hexToHash(bytes: com.google.protobuf.ByteString?): String {
//        if (bytes == null) return "NA"
//        try {
//            val res = hexDecode(bytes.toByteArray())
//            return res
//        } catch (e: Exception) {
//            return "NA"
//        }
//    }
//
//    fun hashToHex(hash: String): ByteString {
//        try {
//            val res = hexEncode(hash)
//            return res.toByteString()
//        } catch (e: Exception) {
//            return ByteString.EMPTY
//        }
//    }

    fun getSignatures(): Result<UpdateMetadata.Signatures> {
        try {
            val b = fetchSignatures()
            val manifest = UpdateMetadata.Signatures.parseFrom(b)

            return Result.success(manifest)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
    fun setupBuffer(taskCount: Int, address: ByteBuffer): Result<Int> {
        try {
            val b = bindBuffer(taskCount, address)

            return Result.success(b)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
    fun dumpPart(id: Int, out: String, verifyHash: Boolean): Result<Int> {
        try {
            val b = dump(id, out, verifyHash)

            return Result.success(b)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun getDumpError(id: Int): Result<String> {
        try {
            val b = fetchDumpError(id)
            return Result.success(b)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun cancelPart(id: Int): Result<Int> {
        try {
            val b = cancelDump(id)
            return Result.success(b)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun getHash(path: String, bufSize: BufSize): Result<String> {
        try {
            val b = calculateHash(path, bufSize.code * 1024)
            return Result.success(b)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}