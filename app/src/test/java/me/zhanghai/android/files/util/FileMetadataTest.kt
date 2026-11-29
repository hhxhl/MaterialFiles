package me.zhanghai.android.files.util

import me.zhanghai.android.files.provider.common.toByteString
import me.zhanghai.android.files.file.asMimeType
import me.zhanghai.android.files.file.asMimeTypeOrNull
import org.junit.Assert.*
import org.junit.Test

class FileMetadataTest {
    @Test fun separatesDirectoryAndFileName() {
        val path = "/storage/emulated/0/Download/report.txt".toByteString().asPathName()
        assertEquals("/storage/emulated/0/Download", path.directoryName.toString())
        assertEquals("report.txt", path.fileName.toString())
    }

    @Test fun handlesCompoundArchiveExtensions() {
        val name = "backup.tar.GZ".toByteString().asFileName()
        assertEquals("GZ", name.singleExtension.toString())
        assertEquals("tar.GZ", name.extensions.toString())
        assertEquals("backup", name.baseName.toString())
    }

    @Test fun preservesNameWithoutExtension() {
        val name = "README".toByteString().asFileName()
        assertEquals("", name.extensions.toString())
        assertEquals("README", name.baseName.toString())
    }

    @Test fun rejectsInvalidFileAndPathNames() {
        assertNull("".toByteString().asFileNameOrNull())
        assertNull("dir/file".toByteString().asFileNameOrNull())
        assertNull("bad\u0000name".toByteString().asPathNameOrNull())
    }

    @Test fun parsesMimeSuffixAndParameters() {
        val mime = "application/ld+json;charset=UTF-8".asMimeType()
        assertEquals("application", mime.type)
        assertEquals("ld+json", mime.subtype)
        assertEquals("json", mime.suffix)
        assertEquals("charset=UTF-8", mime.parameters)
    }

    @Test fun matchesMimeWildcardsAndExplicitParameters() {
        assertTrue("image/*".asMimeType().match("image/png".asMimeType()))
        assertFalse("image/*".asMimeType().match("text/plain".asMimeType()))
        assertTrue("text/plain".asMimeType().match("text/plain;charset=UTF-8".asMimeType()))
        assertFalse("text/plain;charset=UTF-8".asMimeType().match("text/plain;charset=GBK".asMimeType()))
    }

    @Test fun rejectsMissingMimeTypeOrSubtype() {
        assertNull("plain".asMimeTypeOrNull())
        assertNull("/plain".asMimeTypeOrNull())
        assertNull("text/".asMimeTypeOrNull())
        assertNull("text/plain;".asMimeTypeOrNull())
    }
}
