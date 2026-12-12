import io.supabase.storage.Storage
import io.supabase.storage.storage
import io.supabase.storage.storagePath
import io.supabase.testing.createMockedSupabaseClient
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.fail
import kotlin.time.Duration.Companion.minutes

class StoragePathTest {

    @Test
    fun testKeepsRegularPaths() {
        assertEquals("bucket", storagePath("bucket"))
        assertEquals("bucket/folder/file.png", storagePath("bucket", "folder/file.png"))
        assertEquals("bucket/a%20b/c%3Fd", storagePath("bucket", "a b/c?d"))
    }

    @Test
    fun testAllowsDotsInsideSegments() {
        assertEquals("bucket/.hidden/a..b/...", storagePath("bucket", ".hidden/a..b/..."))
        assertEquals("my.bucket", storagePath("my.bucket"))
    }

    @Test
    fun testRejectsDotSegmentsInPath() {
        listOf(
            "..",
            ".",
            "../../../../rest/v1/rpc/f",
            "folder/../../other",
            "folder/./file",
            "folder/..",
        ).forEach { path ->
            assertFailsWith<IllegalArgumentException>(path) { storagePath("bucket", path) }
        }
    }

    @Test
    fun testRejectsDotSegmentsInBucketId() {
        listOf(".", "..", "a/..", "../rest").forEach { bucketId ->
            assertFailsWith<IllegalArgumentException>(bucketId) { storagePath(bucketId) }
            assertFailsWith<IllegalArgumentException>(bucketId) { storagePath(bucketId, "file") }
        }
    }

    @Test
    fun testEncodesEncodedDotsAndBackslash() {
        assertEquals("bucket/%252e%252e/x", storagePath("bucket", "%2e%2e/x"))
        assertEquals("%252e%252e", storagePath("%2e%2e"))
        assertEquals("bucket/a%5Cb", storagePath("bucket", "a\\b"))
    }

    @Test
    fun testEncodesSlashInBucketId() {
        assertEquals("a%2Fb", storagePath("a/b"))
        assertEquals("a%2Fb/file", storagePath("a/b", "file"))
    }

    @Test
    fun testDoesNotSendRequestForDotSegments() = runTest {
        val client = createMockedSupabaseClient(configuration = { install(Storage) }) {
            fail("No request should be sent, but got ${it.url}")
        }
        val bucket = client.storage.from("bucket")
        assertFailsWith<IllegalArgumentException> { bucket.downloadAuthenticated("../../../../rest/v1/rpc/f") }
        assertFailsWith<IllegalArgumentException> { bucket.upload("../../../../rest/v1/rpc/f", byteArrayOf(1)) }
        assertFailsWith<IllegalArgumentException> { bucket.createSignedUrl("../file", expiresIn = 1.minutes) }
        assertFailsWith<IllegalArgumentException> { client.storage.getBucket("..") }
        assertFailsWith<IllegalArgumentException> { client.storage.analytics.deleteBucket("..") }
    }

}
