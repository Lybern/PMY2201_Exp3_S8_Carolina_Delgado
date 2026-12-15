package com.example.appveterinaria.repository

import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Contrato de acceso y gestión de Clientes y sus Mascotas (SRP / DIP).
 */
interface ClienteRepository {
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
        edad: Int,
        delayMs: Long = 1200L
    ): Pair<Cliente, Mascota>

    suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long = 1200L
    ): Mascota
}

/**
 * Implementación local en memoria de Clientes y Mascotas.
 * Al ser `object`, los registros hechos en RegistroViewModel son visibles al instante en MainViewModel.
 */
object ClienteRepositoryLocal : ClienteRepository {

    private val clientesMemoria = mutableListOf<Cliente>()
    private val mascotasMemoria = mutableListOf<Mascota>()

    init {
        reiniciarDatosBase()
    }

    fun reiniciarDatosBase() {
        clientesMemoria.clear()
        mascotasMemoria.clear()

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
        clientesMemoria.addAll(listOf(cliente1, cliente2))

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
        mascotasMemoria.addAll(listOf(mascota1, mascota2))
    }

    override fun obtenerTodos(): List<Cliente> = clientesMemoria.toList()

    override fun obtenerMascotas(): List<Mascota> = mascotasMemoria.toList()

    override fun obtenerMascotasPorCliente(clienteId: String): List<Mascota> =
        mascotasMemoria.filter { it.dueno.id == clienteId }

    override fun buscarPorId(clienteId: String): Cliente? =
        clientesMemoria.find { it.id == clienteId }

    override suspend fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long
    ): Pair<Cliente, Mascota> = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val correoLimpio = correo.trim()
        val existeCorreo = clientesMemoria.any { it.correo.equals(correoLimpio, ignoreCase = true) }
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

        clientesMemoria.add(nuevoCliente)
        mascotasMemoria.add(nuevaMascota)
        Pair(nuevoCliente, nuevaMascota)
    }

    override suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long
    ): Mascota = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val dueno = clientesMemoria.find { it.id == clienteId }
            ?: throw IllegalArgumentException("El cliente seleccionado no existe.")

        val nuevaMascota = Mascota(
            nombre = nombreMascota.trim(),
            especie = especie.trim(),
            raza = raza.ifBlank { "Mestizo" }.trim(),
            edad = edad,
            dueno = dueno
        )
        mascotasMemoria.add(nuevaMascota)
        nuevaMascota
    }
}
