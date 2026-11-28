package eu.kanade.tachiyomi.extension.all.kagane

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BookIndexParserTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun parse(body: String) = json.decodeFromString<BookIndexDto>(body).toBooks()

    @Test
    fun `parses every row using the declared column order`() {
        val books = parse(SAMPLE)

        assertEquals(3, books.size)
        val first = books[0]
        assertEquals("0198a1b2-0000-7000-8000-000000000001", first.id)
        assertEquals("Chapter 1", first.title)
        assertEquals(24, first.pagesCount)
        assertEquals(1f, first.number)
        assertEquals("1", first.chapterNo)
        assertEquals("1", first.volumeNo)
        assertEquals(listOf("Team A"), first.groups.map { it.title })
    }

    @Test
    fun `converts released_at seconds to an ISO date`() {
        assertEquals("2024-01-01T00:00:00Z", parse(SAMPLE)[0].createdAt)
    }

    @Test
    fun `handles numbers sent as strings and missing optional values`() {
        val third = parse(SAMPLE)[2]
        assertEquals(2.5f, third.number)
        assertEquals("", third.title)
        assertNull(third.volumeNo)
        assertNull(third.createdAt)
        assertEquals(0, third.pagesCount)
    }

    @Test
    fun `maps several groups and skips unknown group indexes`() {
        val second = parse(SAMPLE)[1]
        assertEquals(listOf("Team A", "Team B"), second.groups.map { it.title })
        assertTrue(parse(SAMPLE)[2].groups.isEmpty())
    }

    @Test
    fun `works when Kagane reorders the columns`() {
        val body = """
            {"count":1,"fields":["sort_no","title","book_id"],"groups":[],
             "books":[[7,"Chapter 7","id-7"]]}
        """
        val book = parse(body).single()
        assertEquals("id-7", book.id)
        assertEquals("Chapter 7", book.title)
        assertEquals(7f, book.number)
    }

    @Test
    fun `ignores new columns and fields`() {
        val body = """
            {"count":1,"fields":["book_id","title","new_column"],"groups":[],"extra":true,
             "books":[["id-1","Ch 1",{"nested":1}]]}
        """
        assertEquals("id-1", parse(body).single().id)
    }

    @Test
    fun `an empty index gives no chapters`() {
        assertTrue(parse("""{"count":0,"fields":["book_id"],"groups":[],"books":[]}""").isEmpty())
    }

    @Test
    fun `an incomplete index is reported as an API change`() {
        val body = """{"count":2,"fields":["book_id"],"groups":[],"books":[["id-1"]]}"""
        val error = assertThrows(KaganeApiChangedException::class.java) { parse(body) }
        assertTrue(error.message!!.startsWith(API_CHANGED_MESSAGE))
    }

    @Test
    fun `a missing book_id column is reported as an API change`() {
        val body = """{"count":1,"fields":["id","title"],"groups":[],"books":[["x","y"]]}"""
        assertThrows(KaganeApiChangedException::class.java) { parse(body) }
    }

    @Test
    fun `a row without an id is reported as an API change`() {
        val body = """{"count":1,"fields":["book_id","title"],"groups":[],"books":[[null,"y"]]}"""
        assertThrows(KaganeApiChangedException::class.java) { parse(body) }
    }

    @Test
    fun `the old details shape fails to parse`() {
        assertThrows(SerializationException::class.java) {
            parse("""{"series_books":[]}""")
        }
    }

    @Test
    fun `source chapter numbers are used only for known formats`() {
        assertTrue(usesSourceChapterNumber("MangaDex"))
        assertTrue(!usesSourceChapterNumber("Manga"))
        assertTrue(!usesSourceChapterNumber(null))
    }

    companion object {
        private val SAMPLE = """
            {
              "count": 3,
              "fields": ["book_id", "title", "released_at", "page_count", "sort_no", "chapter_no", "volume_no", "group_ix"],
              "groups": [
                {"group_id": "g-1", "title": "Team A"},
                {"group_id": "g-2", "title": "Team B"}
              ],
              "books": [
                ["0198a1b2-0000-7000-8000-000000000001", "Chapter 1", 1704067200, 24, 1, "1", "1", [0]],
                ["0198a1b2-0000-7000-8000-000000000002", "Chapter 2", 1704153600, 30, 2, "2", "1", [0, 1]],
                ["0198a1b2-0000-7000-8000-000000000003", null, null, null, "2.5", "2.5", null, [5]]
              ]
            }
        """.trimIndent()
    }
}
