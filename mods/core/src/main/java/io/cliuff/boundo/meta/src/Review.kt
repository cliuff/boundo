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

package io.cliuff.boundo.meta.src

/**
 * Records the latest review level a new contribution has completed.
 *
 * Start with `@Review` on the new function or implementation class. Keep changes to
 * existing callers small and use an interface at the boundary where practical.
 *
 * Reviewers advance [level] as checks are completed. Remove this annotation once the
 * reviewer approves the integration and verifies the behavior through its normal entry point.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class Review(val level: ReviewLevel = ReviewLevel.Pending)

enum class ReviewLevel {
    /** The contribution is awaiting its first review. */
    Pending,

    /** A reviewer checked the implementation and its immediate call sites. */
    Basic,

    /** A reviewer also confirmed focused verification of the behavior and relevant edge cases. */
    Good,
}
