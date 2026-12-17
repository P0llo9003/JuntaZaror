package com.duoc.juntazaror.viewmodel

import com.duoc.juntazaror.data.repository.ReservaRemoteRepository
import com.duoc.juntazaror.model.BloqueHorario
import com.duoc.juntazaror.remote.ApiException
import com.duoc.juntazaror.testutil.appFalsa
import com.duoc.juntazaror.testutil.reservaFalsa
import com.duoc.juntazaror.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import com.duoc.juntazaror.data.repository.FeriadoRepository
import com.duoc.juntazaror.remote.externa.FeriadoDto

/**
 * Prueba más completa: el flujo de solicitar un arriendo.
 * guardar() valida el formulario, consulta disponibilidad y recién ahí crea la solicitud,
 * por lo que se prueban los tres caminos posibles.
 */
class SolicitarArriendoViewModelTest : StringSpec({
    usarMainDePrueba()

    val fecha = LocalDate.now().plusDays(10).toString()
    val mensajeOcupado = "Esa fecha y horario ya están reservados!! Prueba con otro"

    fun feriados(vararg lista: FeriadoDto): FeriadoRepository {
        val repo = mockk<FeriadoRepository>()
        coEvery { repo.feriadosDe(any()) } returns Result.success(lista.toList())
        return repo
    }

    fun formularioValido(vm: SolicitarArriendoViewModel) {
        vm.actualizarFecha(fecha)
        vm.actualizarBloque(BloqueHorario.TARDE)
        vm.actualizarMotivo("Cumpleaños familiar")
        vm.actualizarPersonas("25")
    }

    "si el bloque está libre crea la solicitud y limpia el formulario" {
        val repo = mockk<ReservaRemoteRepository>()
        coEvery { repo.estaDisponible(fecha, BloqueHorario.TARDE) } returns Result.success(true)
        coEvery { repo.solicitar(3, fecha, BloqueHorario.TARDE, "Cumpleaños familiar", 25) } returns
                Result.success(reservaFalsa())
        val vm = SolicitarArriendoViewModel(appFalsa(), repo, feriados())
        formularioValido(vm)

        vm.guardar(cuentaId = 3)

        vm.guardada.value shouldBe true
        vm.form.value shouldBe SolicitudForm()
    }

    "si el bloque está ocupado avisa y NO crea la solicitud" {
        val repo = mockk<ReservaRemoteRepository>()
        coEvery { repo.estaDisponible(any(), any()) } returns Result.success(false)
        val vm = SolicitarArriendoViewModel(appFalsa(), repo, feriados())
        formularioValido(vm)

        vm.guardar(cuentaId = 3)

        vm.errores.value.general shouldBe mensajeOcupado
        coVerify(exactly = 0) { repo.solicitar(any(), any(), any(), any(), any()) }
    }

    "si otro vecino lo reservó justo antes (409) muestra el mismo aviso" {
        val repo = mockk<ReservaRemoteRepository>()
        coEvery { repo.estaDisponible(any(), any()) } returns Result.success(true)
        coEvery { repo.solicitar(any(), any(), any(), any(), any()) } returns
                Result.failure(ApiException(409, "Bloque ocupado"))
        val vm = SolicitarArriendoViewModel(appFalsa(), repo, feriados())
        formularioValido(vm)

        vm.guardar(cuentaId = 3)

        vm.errores.value.general shouldBe mensajeOcupado
        vm.guardada.value shouldBe false
    }

    // ---------- API externa: feriados ----------

    "si la fecha es feriado muestra el error en el campo fecha y NO llama al backend" {
        val repo = mockk<ReservaRemoteRepository>()
        val feriado = FeriadoDto(date = fecha, localName = "Día de Prueba", name = "Test Day", global = true)
        val vm = SolicitarArriendoViewModel(appFalsa(), repo, feriados(feriado))
        formularioValido(vm)

        vm.feriadoEn(fecha) shouldBe "Día de Prueba"

        vm.guardar(cuentaId = 3)

        vm.errores.value.fecha shouldBe "Es feriado (Día de Prueba). La sede no se arrienda en feriados"
        vm.guardada.value shouldBe false
        coVerify(exactly = 0) { repo.estaDisponible(any(), any()) }
        coVerify(exactly = 0) { repo.solicitar(any(), any(), any(), any(), any()) }
    }

    "si la API de feriados falla avisa, pero igual se puede enviar la solicitud" {
        val repo = mockk<ReservaRemoteRepository>()
        coEvery { repo.estaDisponible(any(), any()) } returns Result.success(true)
        coEvery { repo.solicitar(any(), any(), any(), any(), any()) } returns Result.success(reservaFalsa())
        val feriadosCaidos = mockk<FeriadoRepository>()
        coEvery { feriadosCaidos.feriadosDe(any()) } returns
                Result.failure(ApiException(0, "No se pudo conectar con el servidor"))
        val vm = SolicitarArriendoViewModel(appFalsa(), repo, feriadosCaidos)
        formularioValido(vm)

        vm.errorFeriados.value shouldBe true

        vm.guardar(cuentaId = 3)

        vm.guardada.value shouldBe true
    }
})