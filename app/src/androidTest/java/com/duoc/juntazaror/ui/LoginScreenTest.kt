package com.duoc.juntazaror.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.duoc.juntazaror.ui.screens.LoginScreen
import com.duoc.juntazaror.viewmodel.LoginViewModel
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun al_iniciar_sesion_con_campos_vacios_se_muestran_los_errores() {
        val viewModel = LoginViewModel(ApplicationProvider.getApplicationContext<Application>())
        composeRule.setContent {
            LoginScreen(viewModel = viewModel, onIrARegistro = {}, onLoginExitoso = {})
        }

        // La validación ocurre antes de llamar al backend, así que no necesita red.
        composeRule.onNodeWithText("Iniciar sesión").performClick()

        composeRule.onNodeWithText("El correo es obligatorio").assertIsDisplayed()
        composeRule.onNodeWithText("Debe ingresar su contraseña").assertIsDisplayed()
    }
}
