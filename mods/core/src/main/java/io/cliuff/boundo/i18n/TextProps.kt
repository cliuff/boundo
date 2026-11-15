/*
 * Copyright 2026 Clifford Liu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.cliuff.boundo.i18n

import android.icu.text.BreakIterator
import android.os.Build
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
fun String.graphemes(iterator: BreakIterator): Sequence<String> =
    sequence {
        iterator.setText(this@graphemes)
        var (i0, i1) = 0 to iterator.next()
        while (i1 != BreakIterator.DONE) {
            yield(substring(i0, i1))
            i0 = i1; i1 = iterator.next()
        }
    }

fun String.graphemeSize(iterator: BreakIterator? = null): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        graphemes(iterator ?: BreakIterator.getCharacterInstance()).count()
    } else {
        length
    }
}
