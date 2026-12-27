package com.gondroid.evaluation.presentation.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.core.database.dao.DismissedQuestionDao
import com.gondroid.core.database.entity.DismissedQuestionEntity
import com.gondroid.core.domain.model.Evaluation
import com.gondroid.core.domain.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ReviewErrorsViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val dismissedDao: DismissedQuestionDao
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewErrorsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getAllEvaluations(),
                dismissedDao.getAllDismissedIds()
            ) { evaluations, dismissedKeys ->
                frequentErrors(evaluations, dismissedKeys.toSet(), bankKeys(evaluations))
            }.collect { frequentErrors ->
                _state.update {
                    it.copy(
                        frequentErrors = frequentErrors,
                        isLoading = false
                    )
                }
            }
        }
    }

    /** The [errorKey] of every question in the banks these evaluations came from. */
    private suspend fun bankKeys(evaluations: List<Evaluation>): Set<Int> = evaluations
        .map { it.categoryId }
        .distinct()
        .mapNotNull { repository.getCategoryById(it) }
        .flatMap { category ->
            repository.getQuestionsByCategory(category.id, category.pathJson, isTake = false)
                .first()
                .map { errorKey(category.id, it.id, it.title) }
        }
        .toSet()

    /** [key] is the error's [errorKey], stored in the `question_id` column. */
    fun dismissQuestion(key: Int) = viewModelScope.launch {
        dismissedDao.dismiss(DismissedQuestionEntity(key))
    }
}
