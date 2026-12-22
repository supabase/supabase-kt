import io.supabase.CurrentPlatformTarget
import io.supabase.PlatformTarget
import io.supabase.postgrest.PropertyConversionMethod
import io.supabase.postgrest.query.filter.FilterOperation
import io.supabase.postgrest.query.filter.FilterOperator
import io.supabase.postgrest.query.filter.PostgrestFilterBuilder
import io.supabase.postgrest.query.filter.TextSearchType
import io.ktor.http.decodeURLQueryComponent
import io.ktor.http.formUrlEncode
import io.ktor.http.parametersOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.time.Instant

@Serializable
data class TestData(@SerialName("created_at") val createdAt: Instant)

data class KPropTest(val stringProp: String, val intProp: Int, val booleanProp: Boolean)

data class ReservedProps(val limit: Int, val order: Int, val offset: Int)

class PostgrestFilterBuilderTest {

    @Test
    fun filterFloat() {
        val filter = filterToString {
            eq("id", 1.1)
        }
        assertEquals("id=eq.1.1", filter)
    }

    @Test
    fun eq() {
        val filter = filterToString {
            eq("id", 1)
        }
        assertEquals("id=eq.1", filter)
    }

    @Test
    fun eq_with_reserved() {
        val filter = filterToString {
            eq("time", "2004-09-16T23:59:58.75")
        }
        assertEquals("time=eq.2004-09-16T23:59:58.75", filter)
    }

    @Test
    fun eq_with_quotes() {
        val filter = filterToString {
            eq("message", "Hello, \"World\"")
        }
        assertEquals("message=eq.Hello,+\"World\"", filter)
    }

    @Test
    fun in_quoted() {
        val filter = filterToString {
            isIn("message", listOf("\"Hello, World\"", "Goodbye.", "Greetings"))
        }
        assertEquals("message=in.(\"\\\"Hello,+World\\\"\",\"Goodbye.\",Greetings)", filter)
    }

    @Test
    fun neq() {
        val filter = filterToString {
            neq("id", 1)
        }
        assertEquals("id=neq.1", filter)
    }

    @Test
    fun gt() {
        val filter = filterToString {
            gt("id", 1)
        }
        assertEquals("id=gt.1", filter)
    }

    @Test
    fun gte() {
        val filter = filterToString {
            gte("id", 1)
        }
        assertEquals("id=gte.1", filter)
    }

    @Test
    fun lt() {
        val filter = filterToString {
            lt("id", 1)
        }
        assertEquals("id=lt.1", filter)
    }

    @Test
    fun lte() {
        val filter = filterToString {
            lte("id", 1)
        }
        assertEquals("id=lte.1", filter)
    }

    @Test
    fun like() {
        val filter = filterToString {
            like("name", "_n*")
        }
        assertEquals("name=like._n*", filter)
    }

    @Test
    fun filterNot() {
        val filter = filterToString {
            filterNot("id", FilterOperator.EQ, 1)
        }
        assertEquals("id=not.eq.1", filter)
    }

    @Test
    fun filterNotOperation() {
        val filter = filterToString {
            filterNot(FilterOperation("id", FilterOperator.EQ, 1))
        }
        assertEquals("id=not.eq.1", filter)
    }

    @Test
    fun likeAll() {
        val filter = filterToString {
            likeAll("name", listOf("a", "b"))
        }
        assertEquals("name=like(all).{a,b}", filter)
    }

    @Test
    fun likeAny() {
        val filter = filterToString {
            likeAny("name", listOf("a", "b"))
        }
        assertEquals("name=like(any).{a,b}", filter)
    }

    @Test
    fun ilikeAll() {
        val filter = filterToString {
            ilikeAll("name", listOf("a", "b"))
        }
        assertEquals("name=ilike(all).{a,b}", filter)
    }

    @Test
    fun ilikeAny() {
        val filter = filterToString {
            ilikeAny("name", listOf("a", "b"))
        }
        assertEquals("name=ilike(any).{a,b}", filter)
    }

    @Test
    fun likeAll_emptyList() {
        val filter = filterToString {
            likeAll("name", emptyList())
        }
        assertEquals("name=like(all).{}", filter)
    }

    @Test
    fun likeAny_emptyList() {
        val filter = filterToString {
            likeAny("name", emptyList())
        }
        assertEquals("name=like(any).{}", filter)
    }

    @Test
    fun rangeLte() {
        val filter = filterToString {
            rangeLte("id", 1L to 10L)
        }
        assertEquals("id=nxr.(1,10)", filter)
    }

    @Test
    fun rangeGte() {
        val filter = filterToString {
            rangeGte("id", 1L to 10L)
        }
        assertEquals("id=nxl.(1,10)", filter)
    }

    @Test
    fun rangeLt() {
        val filter = filterToString {
            rangeLt("id", 1L to 10L)
        }
        assertEquals("id=sl.(1,10)", filter)
    }

    @Test
    fun rangeGt() {
        val filter = filterToString {
            rangeGt("id", 1L to 10L)
        }
        assertEquals("id=sr.(1,10)", filter)
    }

    @Test
    fun regexMatch() {
        val filter = filterToString {
            regexMatch("name", "person")
        }
        assertEquals("name=match.person", filter)
    }

    @Test
    fun regexIMatch() {
        val filter = filterToString {
            regexIMatch("name", "person")
        }
        assertEquals("name=imatch.person", filter)
    }

    @Test
    fun match() {
        val query = buildMap {
            put("column1", 1)
            put("column2", "string")
            put("column3", 3.5f)
        }
        val filter = filterToString {
            match(query)
        }
        assertEquals("column1=eq.1&column2=eq.string&column3=eq.3.5", filter)
    }

    @Test
    fun ilike() {
        val filter = filterToString {
            ilike("name", "_n_")
        }
        assertEquals("name=ilike._n_", filter)
    }

    @Test
    fun isIn() {
        val filter = filterToString {
            isIn("id", listOf(1, 2, 3))
        }
        assertEquals("id=in.(1,2,3)", filter)
    }

    @Test
    fun notIn() {
        val filter = filterToString {
            notIn("id", listOf(1, 2, 3))
        }
        assertEquals("id=not.in.(1,2,3)", filter)
    }

    @Test
    fun exact() {
        val filter = filterToString {
            exact("id", null)
        }
        assertEquals("id=is.null", filter)
    }

    @Test
    fun contains() {
        val filter = filterToString {
            contains("name", listOf("n", "a", "m"))
        }
        assertEquals("name=cs.{n,a,m}", filter)
    }

    @Test
    fun contained() {
        val filter = filterToString {
            contained("id", listOf(1, 2, 3))
        }
        assertEquals("id=cd.{1,2,3}", filter)
    }

    @Test
    fun overlaps() {
        val filter = filterToString {
            overlaps("id", listOf(1, 2, 3))
        }
        assertEquals("id=ov.{1,2,3}", filter)
    }

    @Test
    fun contains_escaped() {
        val filter = filterToString {
            contains("tags", listOf("a,b", "c"))
        }
        assertEquals("tags=cs.{\"a,b\",c}", filter)
    }

    @Test
    fun contains_escaped_braces_quotes_and_backslashes() {
        val filter = filterToString {
            contains("tags", listOf("a{b", "c}d", "e\"f", "g\\h"))
        }
        assertEquals("tags=cs.{\"a{b\",\"c}d\",\"e\\\"f\",\"g\\\\h\"}", filter)
    }

    @Test
    fun contains_quoted_empty_and_null_lookalikes() {
        val filter = filterToString {
            contains("tags", listOf("", "NULL", "null"))
        }
        assertEquals("tags=cs.{\"\",\"NULL\",\"null\"}", filter)
    }

    @Test
    fun contains_quoted_surrounding_whitespace() {
        val filter = filterToString {
            contains("tags", listOf(" a "))
        }
        assertEquals("tags=cs.{\"+a+\"}", filter)
    }

    @Test
    fun contains_null_element() {
        val filter = filterToString {
            filter("tags", FilterOperator.CS, listOf("a", null))
        }
        assertEquals("tags=cs.{a,NULL}", filter)
    }

    @Test
    fun contained_escaped() {
        val filter = filterToString {
            contained("tags", listOf("a,b"))
        }
        assertEquals("tags=cd.{\"a,b\"}", filter)
    }

    @Test
    fun overlaps_escaped() {
        val filter = filterToString {
            overlaps("tags", listOf("a,b"))
        }
        assertEquals("tags=ov.{\"a,b\"}", filter)
    }

    @Test
    fun likeAll_escaped() {
        val filter = filterToString {
            likeAll("name", listOf("a{b", "c,d"))
        }
        assertEquals("name=like(all).{\"a{b\",\"c,d\"}", filter)
    }

    @Test
    fun likeAll_emptyPattern() {
        val filter = filterToString {
            likeAll("name", listOf(""))
        }
        assertEquals("name=like(all).{\"\"}", filter)
    }

    @Test
    fun and_or() {
        val filter = filterToString {
            and {
                eq("id", 1)
                or {
                    eq("id", 2)
                    eq("id", 3)
                }
            }
        }
        assertEquals("and=(id.eq.1,or(id.eq.2,id.eq.3))", filter)
    }

    @Test
    fun and_referenced_table() {
        val filter = filterToString {
            and(referencedTable = "shops") {
                eq("id", 1)
                eq("id", 2)
            }
        }
        assertEquals("shops.and=(id.eq.1,id.eq.2)", filter)
    }

    @Test
    fun or_referenced_table() {
        val filter = filterToString {
            or(referencedTable = "shops") {
                eq("id", 1)
                eq("id", 2)
            }
        }
        assertEquals("shops.or=(id.eq.1,id.eq.2)", filter)
    }

    @Test
    fun and_negated() {
        val filter = filterToString {
            and(negate = true) {
                eq("id", 1)
                eq("id", 2)
            }
        }
        assertEquals("not.and=(id.eq.1,id.eq.2)", filter)
    }

    @Test
    fun or_negated() {
        val filter = filterToString {
            or(negate = true) {
                eq("id", 1)
                eq("id", 2)
            }
        }
        assertEquals("not.or=(id.eq.1,id.eq.2)", filter)
    }

    @Test
    fun and_empty() {
        val filter = filterToString {
            and { }
        }
        assertEquals("", filter)
    }

    @Test
    fun or_empty() {
        val filter = filterToString {
            or { }
        }
        assertEquals("", filter)
    }

    @Test
    fun and_escaped() {
        val filter = filterToString {
            and {
                eq("id1", "foo.bar")
                eq("id2", "bar.baz")
            }
        }
        assertEquals("and=(id1.eq.\"foo.bar\",id2.eq.\"bar.baz\")", filter)
    }

    @Test
    fun or_repeated_keepsEveryBlock() {
        val params = filterParams {
            or {
                eq("id", 1)
                eq("id", 2)
            }
            or {
                eq("id", 2)
                eq("id", 3)
            }
        }
        assertEquals(mapOf("or" to listOf("(id.eq.1,id.eq.2)", "(id.eq.2,id.eq.3)")), params)
    }

    @Test
    fun and_repeated_keepsEveryBlock() {
        val params = filterParams {
            and {
                eq("id", 1)
                eq("id", 2)
            }
            and {
                eq("id", 2)
                eq("id", 3)
            }
        }
        assertEquals(mapOf("and" to listOf("(id.eq.1,id.eq.2)", "(id.eq.2,id.eq.3)")), params)
    }

    @Test
    fun or_repeated_negated_keepsEveryBlock() {
        val params = filterParams {
            or(negate = true) { eq("id", 1) }
            or(negate = true) { eq("id", 2) }
        }
        assertEquals(mapOf("not.or" to listOf("(id.eq.1)", "(id.eq.2)")), params)
    }

    @Test
    fun and_repeated_negated_keepsEveryBlock() {
        val params = filterParams {
            and(negate = true) { eq("id", 1) }
            and(negate = true) { eq("id", 2) }
        }
        assertEquals(mapOf("not.and" to listOf("(id.eq.1)", "(id.eq.2)")), params)
    }

    @Test
    fun or_repeated_referencedTable_keepsEveryBlock() {
        val params = filterParams {
            or(referencedTable = "shops") { eq("id", 1) }
            or(referencedTable = "shops") { eq("id", 2) }
        }
        assertEquals(mapOf("shops.or" to listOf("(id.eq.1)", "(id.eq.2)")), params)
    }

    @Test
    fun and_repeated_referencedTable_keepsEveryBlock() {
        val params = filterParams {
            and(referencedTable = "shops") { eq("id", 1) }
            and(referencedTable = "shops") { eq("id", 2) }
        }
        assertEquals(mapOf("shops.and" to listOf("(id.eq.1)", "(id.eq.2)")), params)
    }

    @Test
    fun or_repeated_negated_referencedTable_keepsEveryBlock() {
        val params = filterParams {
            or(negate = true, referencedTable = "shops") { eq("id", 1) }
            or(negate = true, referencedTable = "shops") { eq("id", 2) }
        }
        assertEquals(mapOf("not.shops.or" to listOf("(id.eq.1)", "(id.eq.2)")), params)
    }

    @Test
    fun or_repeated_differentKeys_stayApart() {
        val params = filterParams {
            or { eq("id", 1) }
            or(negate = true) { eq("id", 2) }
            or(referencedTable = "shops") { eq("id", 3) }
        }
        assertEquals(
            mapOf(
                "or" to listOf("(id.eq.1)"),
                "not.or" to listOf("(id.eq.2)"),
                "shops.or" to listOf("(id.eq.3)")
            ),
            params
        )
    }

    @Test
    fun or_repeated_acrossFilterBlocks_keepsEveryBlock() {
        //PostgrestRequestBuilder.filter creates one builder per call, all writing to the same params
        val shared = mutableMapOf<String, List<String>>()
        PostgrestFilterBuilder(PropertyConversionMethod.NONE, shared).or { eq("id", 1) }
        PostgrestFilterBuilder(PropertyConversionMethod.NONE, shared).or { eq("id", 2) }
        assertEquals(mapOf("or" to listOf("(id.eq.1)", "(id.eq.2)")), shared)
    }

    @Test
    fun or_repeated_skipsEmptyBlocks() {
        val params = filterParams {
            or { eq("id", 1) }
            or { }
        }
        assertEquals(mapOf("or" to listOf("(id.eq.1)")), params)
    }

    @Test
    fun or_repeated_nested() {
        val params = filterParams {
            and {
                or {
                    eq("id", 1)
                    eq("id", 2)
                }
                or {
                    eq("id", 3)
                    eq("id", 4)
                }
            }
        }
        assertEquals(mapOf("and" to listOf("(or(id.eq.1,id.eq.2),or(id.eq.3,id.eq.4))")), params)
    }

    @Test
    fun and_repeated_nested_negated() {
        val params = filterParams {
            or {
                and(negate = true) { eq("id", 1) }
                and(negate = true) { eq("id", 2) }
            }
        }
        assertEquals(mapOf("or" to listOf("(not.and(id.eq.1),not.and(id.eq.2))")), params)
    }

    @Test
    fun sl() {
        val filter = filterToString {
            sl("id", 1L to 10L)
        }
        assertEquals("id=sl.(1,10)", filter)
    }

    @Test
    fun sr() {
        val filter = filterToString {
            sr("id", 1L to 10L)
        }
        assertEquals("id=sr.(1,10)", filter)
    }

    @Test
    fun nxl() {
        val filter = filterToString {
            nxl("id", 1L to 10L)
        }
        assertEquals("id=nxl.(1,10)", filter)
    }

    @Test
    fun nxr() {
        val filter = filterToString {
            nxr("id", 1L to 10L)
        }
        assertEquals("id=nxr.(1,10)", filter)
    }

    @Test
    fun adj() {
        val filter = filterToString {
            adjacent("id", 1L to 10L)
        }
        assertEquals("id=adj.(1,10)", filter)
    }

    @Test
    fun cs() {
        val filter = filterToString {
            cs("id", listOf(1, 2))
        }
        assertEquals("id=cs.{1,2}", filter)
    }

    @Test
    fun cd() {
        val filter = filterToString {
            cd("id", listOf(1, 2))
        }
        assertEquals("id=cd.{1,2}", filter)
    }

    @Test
    fun ov() {
        val filter = filterToString {
            ov("id", listOf(1, 2))
        }
        assertEquals("id=ov.{1,2}", filter)
    }

    @Test
    fun propEq() {
        val filter = filterToString {
            KPropTest::intProp eq 1
        }
        assertEquals("intProp=eq.1", filter)
    }

    @Test
    fun propNeq() {
        val filter = filterToString {
            KPropTest::intProp neq 1
        }
        assertEquals("intProp=neq.1", filter)
    }

    @Test
    fun propGt() {
        val filter = filterToString {
            KPropTest::intProp gt 1
        }
        assertEquals("intProp=gt.1", filter)
    }

    @Test
    fun propGte() {
        val filter = filterToString {
            KPropTest::intProp gte 1
        }
        assertEquals("intProp=gte.1", filter)
    }

    @Test
    fun propLt() {
        val filter = filterToString {
            KPropTest::intProp lt 1
        }
        assertEquals("intProp=lt.1", filter)
    }

    @Test
    fun propLte() {
        val filter = filterToString {
            KPropTest::intProp lte 1
        }
        assertEquals("intProp=lte.1", filter)
    }

    @Test
    fun propLike() {
        val filter = filterToString {
            KPropTest::stringProp like "_n*"
        }
        assertEquals("stringProp=like._n*", filter)
    }

    @Test
    fun propMatch() {
        val filter = filterToString {
            KPropTest::stringProp match "person"
        }
        assertEquals("stringProp=match.person", filter)
    }

    @Test
    fun propIlike() {
        val filter = filterToString {
            KPropTest::stringProp ilike "_n*"
        }
        assertEquals("stringProp=ilike._n*", filter)
    }

    @Test
    fun propImatch() {
        val filter = filterToString {
            KPropTest::stringProp imatch "person"
        }
        assertEquals("stringProp=imatch.person", filter)
    }

    @Test
    fun propIsExact() {
        val filter = filterToString {
            KPropTest::booleanProp isExact true
        }
        assertEquals("booleanProp=is.true", filter)
    }

    @Test
    fun propIsIn() {
        val filter = filterToString {
            KPropTest::intProp isIn listOf(1, 2)
        }
        assertEquals("intProp=in.(1,2)", filter)
    }

    @Test
    fun propRangeLt() {
        val filter = filterToString {
            KPropTest::intProp rangeLt (1 to 10)
        }
        assertEquals("intProp=sl.(1,10)", filter)
    }

    @Test
    fun propRangeLte() {
        val filter = filterToString {
            KPropTest::intProp rangeLte (1 to 10)
        }
        assertEquals("intProp=nxr.(1,10)", filter)
    }

    @Test
    fun propRangeGt() {
        val filter = filterToString {
            KPropTest::intProp rangeGt (1 to 10)
        }
        assertEquals("intProp=sr.(1,10)", filter)
    }

    @Test
    fun propRangeGte() {
        val filter = filterToString {
            KPropTest::intProp rangeGte (1 to 10)
        }
        assertEquals("intProp=nxl.(1,10)", filter)
    }

    @Test
    fun propAdjacent() {
        val filter = filterToString {
            KPropTest::intProp adjacent (1 to 10)
        }
        assertEquals("intProp=adj.(1,10)", filter)
    }

    @Test
    fun propOverlaps() {
        val filter = filterToString {
            KPropTest::intProp overlaps listOf(1, 2)
        }
        assertEquals("intProp=ov.{1,2}", filter)
    }

    @Test
    fun propContains() {
        val filter = filterToString {
            KPropTest::intProp contains listOf(1, 2)
        }
        assertEquals("intProp=cs.{1,2}", filter)
    }

    @Test
    fun propContained() {
        val filter = filterToString {
            KPropTest::intProp contained listOf(1, 2)
        }
        assertEquals("intProp=cd.{1,2}", filter)
    }

    @Test
    fun propertyConversionWithSnakeCase() {
        assertEquals("created_at", PropertyConversionMethod.CAMEL_CASE_TO_SNAKE_CASE(TestData::createdAt))
    }

    @Test
    fun propertyConversionWithSerialName() {
        if (CurrentPlatformTarget in listOf(PlatformTarget.JVM, PlatformTarget.ANDROID)) {
            assertEquals("created_at", PropertyConversionMethod.SERIAL_NAME(TestData::createdAt))
        } else {
            assertFails { PropertyConversionMethod.SERIAL_NAME(TestData::createdAt) }
        }
    }

    @Test
    fun textSearchPlain() {
        val filter = filterToString {
            textSearch("description", "apple", TextSearchType.PLAINTO)
        }
        assertEquals("description=plfts.apple", filter)
    }

    @Test
    fun textSearchConfig() {
        val filter = filterToString {
            textSearch("description", "apple", TextSearchType.WEBSEARCH, "english")
        }
        assertEquals("description=wfts(english).apple", filter)
    }

    @Test
    fun textSearchKeepsOtherFiltersOnTheColumn() {
        val params = PostgrestFilterBuilder(PropertyConversionMethod.NONE).apply {
            ilike("description", "%fruit%")
            textSearch("description", "apple", TextSearchType.PLAINTO)
        }.params
        assertEquals(listOf("ilike.%fruit%", "plfts.apple"), params["description"])
    }

    @Test
    fun csPair() {
        val filter = filterToString {
            filter("id", FilterOperator.CS, 1 to 2)
        }
        assertEquals("id=cs.[1,2]", filter)
    }

    @Test
    fun csScalar() {
        val filter = filterToString {
            filter("id", FilterOperator.CS, "foo")
        }
        assertEquals("id=cs.foo", filter)
    }

    @Test
    fun csScalarLogicalExpression() {
        val filter = filterToString {
            and {
                filter("id", FilterOperator.CS, "foo,bar")
            }
        }
        assertEquals("and=(id.cs.\"foo,bar\")", filter)
    }

    @Test
    fun isDistinct() {
        val filter = filterToString {
            filter("id", FilterOperator.ISDISTINCT, 1)
        }
        assertEquals("id=isdistinct.1", filter)
    }

    @Test
    fun isDistinctLogicalExpression() {
        val filter = filterToString {
            and {
                filter("id", FilterOperator.ISDISTINCT, "foo,bar")
            }
        }
        assertEquals("and=(id.isdistinct.\"foo,bar\")", filter)
    }

    @Test
    fun slList() {
        val filter = filterToString {
            filter("id", FilterOperator.SL, listOf(1, 2))
        }
        assertEquals("id=sl.(1,2)", filter)
    }

    @Test
    fun slScalar() {
        val filter = filterToString {
            filter("id", FilterOperator.SL, "foo")
        }
        assertEquals("id=sl.foo", filter)
    }

    @Test
    fun or_quotes_double_quotes_and_backslashes() {
        val filter = filterToString {
            or {
                eq("a", "x\"y")
                eq("b", "x\\y")
            }
        }
        assertEquals("or=(a.eq.\"x\\\"y\",b.eq.\"x\\\\y\")", filter)
    }

    @Test
    fun or_quotes_braces() {
        val filter = filterToString {
            or {
                eq("a", "{a}b")
            }
        }
        assertEquals("or=(a.eq.\"{a}b\")", filter)
    }

    @Test
    fun or_quotes_empty_value_and_surrounding_whitespace() {
        val filter = filterToString {
            or {
                eq("a", "")
                eq("b", " x")
            }
        }
        assertEquals("or=(a.eq.\"\",b.eq.\"+x\")", filter)
    }

    @Test
    fun isIn_quotes_double_quotes_and_backslashes() {
        val filter = filterToString {
            isIn("message", listOf("x\"y", "x\\y"))
        }
        assertEquals("message=in.(\"x\\\"y\",\"x\\\\y\")", filter)
    }

    @Test
    fun isIn_quotes_surrounding_whitespace() {
        val filter = filterToString {
            isIn("message", listOf(" lead", "trail "))
        }
        assertEquals("message=in.(\"+lead\",\"trail+\")", filter)
    }

    @Test
    fun textSearch_is_not_quoted_outside_logical_expressions() {
        val filter = filterToString {
            textSearch("doc", "a,b)", TextSearchType.PLAINTO)
        }
        assertEquals("doc=plfts.a,b)", filter)
    }

    @Test
    fun textSearch_cannot_add_conditions_to_logical_expressions() {
        val filter = filterToString {
            or {
                textSearch("doc", "x,secret.is.true", TextSearchType.PLAINTO)
            }
        }
        assertEquals("or=(doc.plfts.\"x,secret.is.true\")", filter)
    }

    @Test
    fun textSearch_cannot_close_logical_expressions() {
        val filter = filterToString {
            and {
                textSearch("doc", "x)", TextSearchType.PLAINTO, "simple")
                eq("owner", "bob")
            }
        }
        assertEquals("and=(doc.plfts(simple).\"x)\",owner.eq.bob)", filter)
    }

    @Test
    fun contains_is_quoted_in_logical_expressions() {
        val filter = filterToString {
            or {
                contains("tags", listOf("a{b", "c"))
            }
        }
        assertEquals("or=(tags.cs.\"{\\\"a{b\\\",c}\")", filter)
    }

    @Test
    fun likeAny_is_quoted_in_logical_expressions() {
        val filter = filterToString {
            and {
                likeAny("name", listOf("a}b", "c"))
                ilikeAll("title", listOf("d"))
            }
        }
        assertEquals("and=(name.like(any).\"{\\\"a}b\\\",c}\",title.ilike(all).\"{d}\")", filter)
    }

    @Test
    fun range_is_quoted_in_logical_expressions() {
        val filter = filterToString {
            or {
                adjacent("a", 1 to 2)
                filter("b", FilterOperator.OV, 3 to 4)
                filter("c", FilterOperator.SL, listOf(5, 6))
            }
        }
        assertEquals("or=(a.adj.\"(1,2)\",b.ov.\"[3,4]\",c.sl.\"(5,6)\")", filter)
    }

    @Test
    fun range_bounds_are_escaped() {
        val filter = filterToString {
            adjacent("a", "x,y" to "p\"q")
        }
        assertEquals("a=adj.(\"x,y\",\"p\\\"q\")", filter)
    }

    @Test
    fun range_bounds_are_escaped_in_logical_expressions() {
        val filter = filterToString {
            or {
                adjacent("a", "x,y" to "z")
            }
        }
        assertEquals("or=(a.adj.\"(\\\"x,y\\\",z)\")", filter)
    }

    @Test
    fun range_string_is_only_quoted_in_logical_expressions() {
        val topLevel = filterToString {
            filter("a", FilterOperator.SL, "[1,2)")
        }
        assertEquals("a=sl.[1,2)", topLevel)
        val logical = filterToString {
            or {
                filter("a", FilterOperator.SL, "[1,2)")
            }
        }
        assertEquals("or=(a.sl.\"[1,2)\")", logical)
    }

    @Test
    fun reservedColumn_isQuoted_forEveryReservedName() {
        for (column in listOf("select", "columns", "on_conflict", "order", "limit", "offset", "and", "or")) {
            assertEquals(mapOf("\"$column\"" to listOf("eq.1")), filterParams { eq(column, 1) }, column)
        }
    }

    @Test
    fun reservedColumn_isQuoted_forEachFilterMethod() {
        assertEquals("\"limit\"=neq.1", filterToString { neq("limit", 1) })
        assertEquals("\"limit\"=gt.1", filterToString { gt("limit", 1) })
        assertEquals("\"limit\"=gte.1", filterToString { gte("limit", 1) })
        assertEquals("\"limit\"=lt.1", filterToString { lt("limit", 1) })
        assertEquals("\"limit\"=lte.1", filterToString { lte("limit", 1) })
        assertEquals("\"order\"=like.a%", filterToString { like("order", "a%") })
        assertEquals("\"order\"=ilike.a%", filterToString { ilike("order", "a%") })
        assertEquals("\"order\"=match.^a", filterToString { regexMatch("order", "^a") })
        assertEquals("\"order\"=imatch.^a", filterToString { regexIMatch("order", "^a") })
        assertEquals("\"order\"=like(all).{a%,b%}", filterToString { likeAll("order", listOf("a%", "b%")) })
        assertEquals("\"order\"=like(any).{a%}", filterToString { likeAny("order", listOf("a%")) })
        assertEquals("\"order\"=ilike(all).{a%}", filterToString { ilikeAll("order", listOf("a%")) })
        assertEquals("\"order\"=ilike(any).{a%}", filterToString { ilikeAny("order", listOf("a%")) })
        assertEquals("\"offset\"=is.null", filterToString { exact("offset", null) })
        assertEquals("\"offset\"=in.(1,2)", filterToString { isIn("offset", listOf(1, 2)) })
        assertEquals("\"offset\"=not.in.(1,2)", filterToString { notIn("offset", listOf(1, 2)) })
        assertEquals("\"select\"=cs.{1}", filterToString { contains("select", listOf(1)) })
        assertEquals("\"select\"=cd.{1}", filterToString { contained("select", listOf(1)) })
        assertEquals("\"select\"=ov.{1}", filterToString { overlaps("select", listOf(1)) })
        assertEquals("\"columns\"=sl.(1,2)", filterToString { sl("columns", 1 to 2) })
        assertEquals("\"columns\"=sr.(1,2)", filterToString { sr("columns", 1 to 2) })
        assertEquals("\"columns\"=nxl.(1,2)", filterToString { nxl("columns", 1 to 2) })
        assertEquals("\"columns\"=nxr.(1,2)", filterToString { nxr("columns", 1 to 2) })
        assertEquals("\"columns\"=adj.(1,2)", filterToString { adjacent("columns", 1 to 2) })
        assertEquals("\"on_conflict\"=fts.cat", filterToString { textSearch("on_conflict", "cat", TextSearchType.NONE) })
        assertEquals("\"and\"=eq.1", filterToString { match(mapOf("and" to 1)) })
        assertEquals("\"or\"=not.eq.1", filterToString { filterNot("or", FilterOperator.EQ, 1) })
        assertEquals("\"limit\"=eq.1", filterToString { filter(FilterOperation("limit", FilterOperator.EQ, 1)) })
    }

    @Test
    fun reservedColumn_isQuoted_forPropertyFilters() {
        val filter = PostgrestFilterBuilder(PropertyConversionMethod.NONE).apply {
            ReservedProps::limit eq 1
            ReservedProps::order isIn listOf(1, 2)
            ReservedProps::offset notIn listOf(3)
        }.params
        assertEquals(
            mapOf("\"limit\"" to listOf("eq.1"), "\"order\"" to listOf("in.(1,2)"), "\"offset\"" to listOf("not.in.(3)")),
            filter
        )
    }

    @Test
    fun reservedColumn_afterEmbedPath_quotesLastSegment() {
        for (column in listOf("order", "limit", "offset", "and", "or")) {
            assertEquals(mapOf("plans.\"$column\"" to listOf("eq.1")), filterParams { eq("plans.$column", 1) }, column)
        }
        assertEquals(mapOf("a.b.\"limit\"" to listOf("eq.1")), filterParams { eq("a.b.limit", 1) })
    }

    @Test
    fun wholeKeyReservedColumn_afterEmbedPath_staysBare() {
        assertEquals(mapOf("plans.select" to listOf("eq.1")), filterParams { eq("plans.select", 1) })
        assertEquals(mapOf("plans.columns" to listOf("eq.1")), filterParams { eq("plans.columns", 1) })
        assertEquals(mapOf("plans.on_conflict" to listOf("eq.1")), filterParams { eq("plans.on_conflict", 1) })
    }

    @Test
    fun nonReservedColumn_staysBare() {
        assertEquals(mapOf("limits" to listOf("eq.1")), filterParams { eq("limits", 1) })
        assertEquals(mapOf("order.id" to listOf("eq.1")), filterParams { eq("order.id", 1) })
        assertEquals(mapOf("Limit" to listOf("eq.1")), filterParams { eq("Limit", 1) })
        assertEquals(mapOf("limit->x" to listOf("eq.1")), filterParams { eq("limit->x", 1) })
    }

    @Test
    fun alreadyQuotedColumn_isSentUnchanged() {
        assertEquals(mapOf("\"limit\"" to listOf("eq.1")), filterParams { eq("\"limit\"", 1) })
        assertEquals(mapOf("plans.\"order\"" to listOf("eq.1")), filterParams { eq("plans.\"order\"", 1) })
    }

    @Test
    fun reservedColumn_insideLogicalExpression_staysBare() {
        assertEquals("or=(limit.eq.1,order.eq.2)", filterToString {
            or {
                eq("limit", 1)
                eq("order", 2)
            }
        })
        assertEquals("and=(or.eq.1,and(limit.eq.2))", filterToString {
            and {
                eq("or", 1)
                and { eq("limit", 2) }
            }
        })
    }

    @Test
    fun logicalOperatorKeys_stayBare() {
        assertEquals(mapOf("plans.or" to listOf("(id.eq.1)")), filterParams { or(referencedTable = "plans") { eq("id", 1) } })
        assertEquals(mapOf("not.and" to listOf("(id.eq.1)")), filterParams { and(negate = true) { eq("id", 1) } })
        assertEquals(mapOf("or" to listOf("(id.eq.1)")), filterParams { or { eq("id", 1) } })
    }

    private fun filterParams(builder: PostgrestFilterBuilder.() -> Unit): Map<String, List<String>> {
        return PostgrestFilterBuilder(PropertyConversionMethod.NONE).apply(block = builder).params
    }

    private fun filterToString(builder: PostgrestFilterBuilder.() -> Unit): String {
        return PostgrestFilterBuilder(PropertyConversionMethod.NONE).apply(block = builder).params.mapValues { (_, value) ->
            listOf(
                value.first()
            )
        }.let {
            parametersOf(it).formUrlEncode()
        }.decodeURLQueryComponent()
    }

}