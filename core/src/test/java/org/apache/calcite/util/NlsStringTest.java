/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to you under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.calcite.util;

import org.apache.calcite.sql.SqlCollation;

import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.TreeSet;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;

/**
 * Tests for {@link NlsString}, in particular
 * {@link NlsString#compareTo(NlsString)} consistency with
 * {@link NlsString#equals(Object)}.
 */
class NlsStringTest {

  /** Test that compareTo() is consistent with equals(): two NlsString
   * objects that differ only in charset should compare as non-zero
   * even though their string values are identical. */
  @Test void testCompareToConsistentWithEqualsCharset() {
    final NlsString utf8 = new NlsString("abc", "UTF-8", null);
    final NlsString latin1 = new NlsString("abc", "ISO-8859-1", null);

    assertThat("equals() must return false for different charsets",
        utf8.equals(latin1), is(false));
    assertThat("compareTo() must return non-zero when equals() returns false",
        utf8.compareTo(latin1) != 0, is(true));
  }

  /** Test that compareTo() is consistent with equals() when NlsString
   * objects differ only in collation. */
  @Test void testCompareToConsistentWithEqualsCollation() {
    // Use SqlCollations with different charsets so they have different
    // collation names (and thus equals() returns false).
    final SqlCollation utf8Collation =
        new SqlCollation(SqlCollation.Coercibility.COERCIBLE,
            Locale.ENGLISH,
            java.nio.charset.Charset.forName("UTF-8"),
            "primary");
    final SqlCollation latin1Collation =
        new SqlCollation(SqlCollation.Coercibility.COERCIBLE,
            Locale.ENGLISH,
            java.nio.charset.Charset.forName("ISO-8859-1"),
            "primary");

    final NlsString a = new NlsString("abc", "UTF-8", utf8Collation);
    final NlsString b = new NlsString("abc", "UTF-8", latin1Collation);

    assertThat("equals() must return false for different collations",
        a.equals(b), is(false));
    assertThat("compareTo() must return non-zero when equals() returns false",
        a.compareTo(b) != 0, is(true));
  }

  /** Test that a TreeSet does not collapse NlsString values that differ
   * only in charset metadata. */
  @Test void testTreeSetDoesNotCollapseDistinctCharsets() {
    final NlsString utf8 = new NlsString("abc", "UTF-8", null);
    final NlsString latin1 = new NlsString("abc", "ISO-8859-1", null);

    final TreeSet<NlsString> set = new TreeSet<>();
    set.add(utf8);
    set.add(latin1);

    assertThat("TreeSet should keep both entries with different charsets",
        set, hasSize(2));
  }

  /** Test that a TreeSet does not collapse NlsString values that differ
   * only in collation metadata. */
  @Test void testTreeSetDoesNotCollapseDistinctCollations() {
    final SqlCollation utf8Collation =
        new SqlCollation(SqlCollation.Coercibility.COERCIBLE,
            Locale.ENGLISH,
            java.nio.charset.Charset.forName("UTF-8"),
            "primary");
    final SqlCollation latin1Collation =
        new SqlCollation(SqlCollation.Coercibility.COERCIBLE,
            Locale.ENGLISH,
            java.nio.charset.Charset.forName("ISO-8859-1"),
            "primary");

    final NlsString a = new NlsString("abc", "UTF-8", utf8Collation);
    final NlsString b = new NlsString("abc", "UTF-8", latin1Collation);

    final TreeSet<NlsString> set = new TreeSet<>();
    set.add(a);
    set.add(b);

    assertThat("TreeSet should keep both entries with different collations",
        set, hasSize(2));
  }

  /** Test that compareTo() returns zero for truly equal NlsString objects. */
  @Test void testCompareToEqualNlsStrings() {
    final SqlCollation collation =
        new SqlCollation(SqlCollation.Coercibility.COERCIBLE);
    final NlsString a = new NlsString("abc", "UTF-8", collation);
    final NlsString b = new NlsString("abc", "UTF-8", collation);

    assertThat("compareTo() should return 0 for equal NlsStrings",
        a.compareTo(b), is(0));
    assertThat("equals() should return true", a.equals(b), is(true));
  }

  /** Test that compareTo() orders by string value first. */
  @Test void testCompareToStringValueOrder() {
    final NlsString a = new NlsString("aaa", "UTF-8", null);
    final NlsString b = new NlsString("bbb", "UTF-8", null);

    assertThat(a.compareTo(b), lessThan(0));
    assertThat(b.compareTo(a), greaterThan(0));
  }

  /** Test that compareTo() uses string value as primary ordering key
   * and charset as secondary. */
  @Test void testCompareToStringValuePrecedence() {
    final NlsString a = new NlsString("aaa", "UTF-8", null);
    final NlsString b = new NlsString("bbb", "ISO-8859-1", null);

    // Different string values dominate, regardless of charset
    assertThat(a.compareTo(b), lessThan(0));
    assertThat(b.compareTo(a), greaterThan(0));
  }
}
