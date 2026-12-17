package com.duoc.juntazaror.testutil

import android.app.Application
import com.duoc.juntazaror.model.BloqueHorario
import com.duoc.juntazaror.model.EstadoReserva
import com.duoc.juntazaror.model.Rol
import com.duoc.juntazaror.remote.dto.CuentaDto
import com.duoc.juntazaror.remote.dto.ReservaDto
import io.kotest.core.spec.Spec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * Los ViewModels usan viewModelScope, que corre en Dispatchers.Main.
 * En las pruebas (JVM) no existe el hilo principal de Android, así que lo
 * reemplazamos por un dispatcher de prueba.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun Spec.usarMainDePrueba() {
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }
}

/** Application falsa: los AndroidViewModel la necesitan en el constructor. */
fun appFalsa(): Application = mockk(relaxed = true)

fun cuentaFalsa(id: Long = 1, rol: Rol = Rol.VECINO) =
    CuentaDto(id, "Vecino $id", "vecino$id@demo.cl", rol, null, null)

fun reservaFalsa(id: Long = 1) =
    ReservaDto(
        id = id, cuentaId = 1, fecha = "2030-01-10", bloque = BloqueHorario.TARDE,
        bloqueEtiqueta = BloqueHorario.TARDE.etiqueta, motivo = "Cumpleaños",
        cantidadPersonas = 20, estado = EstadoReserva.PENDIENTE, resueltaPorId = null,
        creadaEn = null, solicitante = "Vecino 1"
    )
