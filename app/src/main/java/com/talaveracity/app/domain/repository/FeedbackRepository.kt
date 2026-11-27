package com.talaveracity.app.domain.repository

import com.talaveracity.app.domain.model.FeedbackSubmission

interface FeedbackRepository {
    suspend fun submitFeedback(submission: FeedbackSubmission): Result<Unit>
}
