package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.util.Validaciones
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel dedicado exclusivamente al registro de Clientes y Mascotas (SRP).
 * Reemplaza la responsabilidad de clientes que antes sobrecargaba RegistroViewModel,
 * observa StateFlow reactivo del repositorio y ofrece validaciones en tiempo real.
 */
class ClientesViewModel(
    private val clienteRepository: ClienteRepository,
    private val demoraSimuladaMs: Long = 600L,
    flowDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) : ViewModel() {

    private val flujoScope = CoroutineScope(SupervisorJob() + flowDispatcher)

    val clientes: StateFlow<List<Cliente>> = clienteRepository.clientes
    val mascotas: StateFlow<List<Mascota>> = clienteRepository.mascotas

    val mascotasPorCliente: StateFlow<Map<String, List<Mascota>>> = mascotas
        .map { lista -> lista.groupBy { it.dueno.id } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = mascotas.value.groupBy { it.dueno.id }
        )

    var modoRegistro by mutableStateOf("nuevo")
        private set

    var clienteExistenteId by mutableStateOf(clientes.value.firstOrNull()?.id.orEmpty())
        private set

    var nombreDueno by mutableStateOf("")
        private set

    var correo by mutableStateOf("")
        private set

    var telefono by mutableStateOf("")
        private set

    var direccion by mutableStateOf("")
        private set

    var contrasenia by mutableStateOf("")
        private set

    var nombreMascota by mutableStateOf("")
        private set

    var especie by mutableStateOf("Perro")
        private set

    var raza by mutableStateOf("")
        private set

    var edad by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeCarga by mutableStateOf("")
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var esErrorMensaje by mutableStateOf(false)
        private set

    // Validaciones en tiempo real (se muestran apenas el usuario comienza a escribir)
    val errorNombreDueno: String?
        get() = if (nombreDueno.isNotEmpty()) Validaciones.validarNombre(nombreDueno, "El nombre") else null

    val errorCorreo: String?
        get() = if (correo.isNotEmpty()) Validaciones.validarCorreo(correo) else null

    val errorTelefono: String?
        get() = if (telefono.isNotEmpty()) Validaciones.validarTelefono(telefono) else null

    val errorContrasenia: String?
        get() = if (contrasenia.isNotEmpty()) Validaciones.validarContrasenia(contrasenia) else null

    val errorNombreMascota: String?
        get() = if (nombreMascota.isNotEmpty()) Validaciones.validarNombre(nombreMascota, "El nombre de la mascota") else null

    val errorEdad: String?
        get() = if (edad.isNotEmpty()) Validaciones.validarEdadMascota(edad) else null

    val clienteExistenteActual: Cliente?
        get() = clientes.value.find { it.id == clienteExistenteId } ?: clientes.value.firstOrNull()

    fun onModoRegistroChange(nuevoModo: String) {
        modoRegistro = nuevoModo
        if (clienteExistenteId.isBlank()) {
            clienteExistenteId = clientes.value.firstOrNull()?.id.orEmpty()
        }
        limpiarMensaje()
    }

    fun onClienteExistenteChange(clienteId: String) {
        clienteExistenteId = clienteId
    }

    fun onNombreDuenoChange(valor: String) { nombreDueno = valor }
    fun onCorreoChange(valor: String) { correo = valor }
    fun onTelefonoChange(valor: String) { telefono = valor }
    fun onDireccionChange(valor: String) { direccion = valor }
    fun onContraseniaChange(valor: String) { contrasenia = valor }
    fun onNombreMascotaChange(valor: String) { nombreMascota = valor }
    fun onEspecieChange(valor: String) { especie = valor }
    fun onRazaChange(valor: String) { raza = valor }
    fun onEdadChange(valor: String) { edad = valor }

    fun limpiarFormulario() {
        limpiarCamposSinMensaje()
        limpiarMensaje()
    }

    fun guardarRegistro() {
        if (modoRegistro == "nuevo") {
            val error = Validaciones.validarRegistro(
                nombreDueno = nombreDueno,
                correo = correo,
                telefono = telefono,
                contrasenia = contrasenia,
                nombreMascota = nombreMascota,
                edadTexto = edad
            )
            if (error != null) {
                esErrorMensaje = true
                mensajeEstado = error
                return
            }
            viewModelScope.launch { ejecutarRegistrarNuevoCliente() }
        } else {
            val idDestino = clienteExistenteActual?.id.orEmpty()
            if (idDestino.isBlank()) {
                esErrorMensaje = true
                mensajeEstado = "Selecciona un dueño registrado."
                return
            }
            clienteExistenteId = idDestino
            val error = Validaciones.validarMascota(
                nombreMascota = nombreMascota,
                edadTexto = edad
            )
            if (error != null) {
                esErrorMensaje = true
                mensajeEstado = error
                return
            }
            viewModelScope.launch { ejecutarAgregarMascotaExistente() }
        }
    }

    internal suspend fun ejecutarRegistrarNuevoCliente() {
        val edadNumero = edad.filter { it.isDigit() }.toInt()
        cargando = true
        mensajeCarga = "Registrando cliente y mascota..."
        try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val (nuevoCliente, nuevaMascota) = clienteRepository.registrarClienteYMascota(
                nombreDueno = nombreDueno,
                correo = correo,
                telefono = telefono,
                direccion = direccion,
                contraseniaPlana = contrasenia,
                nombreMascota = nombreMascota,
                especie = especie,
                raza = raza,
                edad = edadNumero
            )
            clienteExistenteId = nuevoCliente.id
            limpiarCamposSinMensaje()
            esErrorMensaje = false
            mensajeEstado =
                "Registrado: ${nuevoCliente.nombre} con ${nuevaMascota.nombre} (${nuevaMascota.especie}). Total clientes: ${clientes.value.size}"
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al registrar cliente y mascota."
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    internal suspend fun ejecutarAgregarMascotaExistente() {
        val edadNumero = edad.filter { it.isDigit() }.toInt()
        val idDestino = clienteExistenteActual?.id.orEmpty()
        cargando = true
        mensajeCarga = "Asociando nueva mascota al dueño..."
        try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val nuevaMascota = clienteRepository.agregarMascotaACliente(
                clienteId = idDestino,
                nombreMascota = nombreMascota,
                especie = especie,
                raza = raza,
                edad = edadNumero
            )
            nombreMascota = ""
            raza = ""
            edad = ""
            val cantidad = mascotasPorCliente.value[idDestino]?.size ?: 0
            esErrorMensaje = false
            mensajeEstado =
                "Mascota ${nuevaMascota.nombre} agregada a ${nuevaMascota.dueno.nombre} (ahora tiene $cantidad mascota(s))."
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al asociar mascota."
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    fun limpiarMensaje() {
        mensajeEstado = ""
        esErrorMensaje = false
    }

    private fun limpiarCamposSinMensaje() {
        nombreDueno = ""
        correo = ""
        telefono = ""
        direccion = ""
        contrasenia = ""
        nombreMascota = ""
        raza = ""
        edad = ""
    }

    override fun onCleared() {
        super.onCleared()
        flujoScope.cancel()
    }
}
