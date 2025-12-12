package edu.itvo.rentamesasysillas.domain.usecase

import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.repository.MobiliarioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetInventarioUseCase @Inject constructor(
    private val repository: MobiliarioRepository
) {
    operator fun invoke(): Flow<List<Mobiliario>> = repository.getAllMobiliario()
}