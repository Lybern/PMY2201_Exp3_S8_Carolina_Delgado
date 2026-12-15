package com.example.appveterinaria.repository

import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Contrato de acceso y gestión de Clientes y sus Mascotas (SRP / DIP).
 * Expone StateFlow reactivos para que todos los ViewModels se actualicen solos sin refrescos manuales,
 * y mantiene el modelo libre de simulaciones de espera de presentación (sin delayMs).
 */
interface ClienteRepository {
    val clientes: StateFlow<List<Cliente>>
    val mascotas: StateFlow<List<Mascota>>

    fun obtenerTodos(): List<Cliente>
    fun obtenerMascotas(): List<Mascota>
    fun obtenerMascotasPorCliente(clienteId: String): List<Mascota>
    fun buscarPorId(clienteId: String): Cliente?

    suspend fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Pair<Cliente, Mascota>

    suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Mascota
}

/**
 * Implementación local en memoria de Clientes y Mascotas basada en StateFlow.
 * Al exponer flujos observables, cualquier cambio realizado en una Activity o ViewModel
 * se refleja automáticamente en el resto de la aplicación.
 */
object ClienteRepositoryLocal : ClienteRepository {

    private val _clientes = MutableStateFlow<List<Cliente>>(emptyList())
    override val clientes: StateFlow<List<Cliente>> = _clientes.asStateFlow()

    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    override val mascotas: StateFlow<List<Mascota>> = _mascotas.asStateFlow()

    init {
        reiniciarDatosBase()
    }

    fun reiniciarDatosBase() {
        val cliente1 = Cliente(
            id = "cli-001",
            nombre = "Carolina Delgado",
            telefono = "+56 9 8765 4321",
            correo = "carolina@vetcare.cl",
            direccion = "Av. Providencia 1420, Santiago",
            contraseniaHash = Seguridad.hashContrasenia("vet2026")
        )
        val cliente2 = Cliente(
            id = "cli-002",
            nombre = "Matías Rojas",
            telefono = "+56 9 9123 4567",
            correo = "matias.rojas@vetcare.cl",
            direccion = "Av. Apoquindo 845, Las Condes",
            contraseniaHash = Seguridad.hashContrasenia("vet2026")
        )

        val mascota1 = Mascota(
            id = "mas-001",
            nombre = "Luna",
            especie = "Perro",
            raza = "Golden Retriever",
            edad = 3,
            dueno = cliente1
        )
        val mascota2 = Mascota(
            id = "mas-002",
            nombre = "Milo",
            especie = "Gato",
            raza = "Siamés",
            edad = 2,
            dueno = cliente2
        )

        _clientes.value = listOf(cliente1, cliente2)
        _mascotas.value = listOf(mascota1, mascota2)
    }

    override fun obtenerTodos(): List<Cliente> = _clientes.value

    override fun obtenerMascotas(): List<Mascota> = _mascotas.value

    override fun obtenerMascotasPorCliente(clienteId: String): List<Mascota> =
        _mascotas.value.filter { it.dueno.id == clienteId }

    override fun buscarPorId(clienteId: String): Cliente? =
        _clientes.value.find { it.id == clienteId }

    override suspend fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Pair<Cliente, Mascota> {
        val correoLimpio = correo.trim()
        val existeCorreo = _clientes.value.any { it.correo.equals(correoLimpio, ignoreCase = true) }
        if (existeCorreo) {
            throw IllegalArgumentException(
                "Ya existe un cliente registrado con el correo $correoLimpio. Usa 'Dueño existente'."
            )
        }

        val nuevoCliente = Cliente(
            nombre = nombreDueno.trim(),
            telefono = telefono.trim(),
            correo = correoLimpio,
            direccion = direccion.ifBlank { "Santiago" }.trim(),
            contraseniaHash = Seguridad.hashContrasenia(contraseniaPlana)
        )
        val nuevaMascota = Mascota(
            nombre = nombreMascota.trim(),
            especie = especie.trim(),
            raza = raza.ifBlank { "Mestizo" }.trim(),
            edad = edad,
            dueno = nuevoCliente
        )

        _clientes.update { it + nuevoCliente }
        _mascotas.update { it + nuevaMascota }
        return Pair(nuevoCliente, nuevaMascota)
    }

    override suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Mascota {
        val dueno = buscarPorId(clienteId)
            ?: throw IllegalArgumentException("El cliente seleccionado no existe.")

        val nuevaMascota = Mascota(
            nombre = nombreMascota.trim(),
            especie = especie.trim(),
            raza = raza.ifBlank { "Mestizo" }.trim(),
            edad = edad,
            dueno = dueno
        )
        _mascotas.update { it + nuevaMascota }
        return nuevaMascota
    }
}
