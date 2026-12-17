package com.duoc.juntazaror.repository

import com.duoc.juntazaror.data.repository.CuentaRemoteRepository
import com.duoc.juntazaror.remote.ApiService
import com.duoc.juntazaror.testutil.cuentaFalsa
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class CuentaRemoteRepositoryTest : StringSpec({

    "listar() debe retornar la lista de cuentas simulada" {
        // 1. Simulamos la respuesta del backend
        val cuentasFalsas = listOf(cuentaFalsa(1), cuentaFalsa(2))
        // 2. Creamos un mock de ApiService
        val mockApi = mockk<ApiService>()
        coEvery { mockApi.listarCuentas(any()) } returns cuentasFalsas
        // 3. Inyectamos el mock en el repositorio
        val repo = CuentaRemoteRepository(mockApi)
        // 4. Ejecutamos y comprobamos
        runTest {
            repo.listar().getOrThrow() shouldContainExactly cuentasFalsas
        }
    }
})
