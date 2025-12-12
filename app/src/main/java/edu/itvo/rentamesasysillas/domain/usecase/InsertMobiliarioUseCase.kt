package edu.itvo.rentamesasysillas.domain.usecase

import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.repository.MobiliarioRepository
import javax.inject.Inject

class InsertMobiliarioUseCase @Inject constructor(
    private val repository: MobiliarioRepository
) {
    suspend operator fun invoke(mobiliario: Mobiliario) {
        repository.insertMobiliario(mobiliario)
    }
}