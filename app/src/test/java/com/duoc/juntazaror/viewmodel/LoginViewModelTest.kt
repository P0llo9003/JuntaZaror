package com.duoc.juntazaror.viewmodel

import com.duoc.juntazaror.data.repository.CuentaRemoteRepository
import com.duoc.juntazaror.model.Rol
import com.duoc.juntazaror.notificaciones.NotificadorReservas
import com.duoc.juntazaror.testutil.appFalsa
import com.duoc.juntazaror.testutil.cuentaFalsa
import com.duoc.juntazaror.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class LoginViewModelTest : StringSpec({
    usarMainDePrueba()

    "con campos vacíos muestra errores y no llama al backend" {
        val repo = mockk<CuentaRemoteRepository>()
        val vm = LoginViewModel(appFalsa(), repo, mockk<NotificadorReservas>(relaxed = true))

        vm.iniciarSesion { }

        vm.errores.value.email shouldBe "El correo es obligatorio"
        vm.errores.value.passwordHush shouldBe "Debe ingresar su contraseña"
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    "login exitoso guarda el usuario y entrega su rol" {
        val repo = mockk<CuentaRemoteRepository>()
        coEvery { repo.login("directiva@demo.cl", "Demo1234") } returns
            Result.success(cuentaFalsa(1, Rol.DIRECTIVA))
        val vm = LoginViewModel(appFalsa(), repo, mockk<NotificadorReservas>(relaxed = true))
        var rolRecibido: Rol? = null

        vm.actualizarCorreo("directiva@demo.cl")
        vm.actualizarClaveHush("Demo1234")
        vm.iniciarSesion { rolRecibido = it }

        rolRecibido shouldBe Rol.DIRECTIVA
        vm.usuario.value?.id shouldBe 1
    }
})
