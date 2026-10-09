package com.example.codasuaka.ui.screen.kasir

import com.example.codasuaka.data.remote.dto.BarangJasaDto
import com.example.codasuaka.data.remote.dto.CreateNotaRequest
import com.example.codasuaka.data.remote.dto.NotaDto
import com.example.codasuaka.domain.repository.KasirRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KasirViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var kasirRepository: KasirRepository

    private fun produk(
        id: Int,
        nama: String = "Produk $id",
        kategori: String? = "Minuman",
        hargaJual: Double = 10_000.0
    ) = BarangJasaDto(
        id = id,
        instansiId = "inst-1",
        nama = nama,
        jenis = "barang",
        kategori = kategori,
        satuan = "pcs",
        hargaJual = hargaJual,
        hargaBeli = null,
        stok = 10,
        isActive = true,
        keterangan = null,
        createdAt = null,
        updatedAt = null
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        kasirRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadBarangJasa success populates products and categories`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns
            Result.success(listOf(produk(1, kategori = "Minuman"), produk(2, kategori = "Makanan")))

        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse("isLoading harus false setelah selesai", state.isLoading)
        assertEquals(2, state.allProducts.size)
        assertEquals(listOf("Semua", "Minuman", "Makanan"), state.categories)
        assertNull(state.loadError)
    }

    @Test
    fun `loadBarangJasa failure sets loadError`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns
            Result.failure(Exception("koneksi gagal"))

        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("koneksi gagal", state.loadError)
        assertTrue(state.allProducts.isEmpty())
    }

    @Test
    fun `addToCart increments quantity and totals`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns Result.success(emptyList())
        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        val item = produk(1, hargaJual = 15_000.0)
        viewModel.addToCart(item)
        viewModel.addToCart(item)

        val state = viewModel.uiState.value
        assertEquals(1, state.cartItems.size)
        assertEquals(2, state.cartItems[1]!!.quantity)
        assertEquals(30_000.0, state.totalPrice, 0.001)
        assertEquals(2, state.totalItems)
    }

    @Test
    fun `removeFromCart decrements then drops the line`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns Result.success(emptyList())
        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        val item = produk(1, hargaJual = 5_000.0)
        viewModel.addToCart(item)
        viewModel.addToCart(item)
        viewModel.removeFromCart(item)

        assertEquals(1, viewModel.uiState.value.cartItems[1]!!.quantity)

        viewModel.removeFromCart(item)
        assertTrue(viewModel.uiState.value.cartItems.isEmpty())
        assertEquals(0, viewModel.uiState.value.totalItems)
    }

    @Test
    fun `checkout success clears cart and exposes nota while sending tipe penjualan`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns Result.success(emptyList())
        val requestSlot = slot<CreateNotaRequest>()
        val nota = mockk<NotaDto>(relaxed = true)
        coEvery { kasirRepository.createNota(capture(requestSlot)) } returns Result.success(nota)

        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        viewModel.addToCart(produk(1, hargaJual = 20_000.0))
        viewModel.checkout()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isCheckingOut)
        assertTrue("Cart harus dikosongkan setelah checkout sukses", state.cartItems.isEmpty())
        assertNotNull("Nota sukses harus tersedia", state.checkoutSuccessNota)
        assertEquals("penjualan", requestSlot.captured.tipe)
        assertEquals(1, requestSlot.captured.items.size)
        assertEquals(20_000.0, requestSlot.captured.items.first().hargaSatuan, 0.001)
    }

    @Test
    fun `checkout with empty cart is a no-op`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns Result.success(emptyList())
        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        viewModel.checkout()
        advanceUntilIdle()

        coVerify(exactly = 0) { kasirRepository.createNota(any()) }
        assertNull(viewModel.uiState.value.checkoutSuccessNota)
    }

    @Test
    fun `checkout failure sets checkoutError and keeps cart`() = runTest {
        coEvery { kasirRepository.getBarangJasaList(jenis = null, isActive = true) } returns Result.success(emptyList())
        coEvery { kasirRepository.createNota(any()) } returns Result.failure(Exception("stok habis"))

        val viewModel = KasirViewModel(kasirRepository)
        advanceUntilIdle()

        viewModel.addToCart(produk(1))
        viewModel.checkout()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isCheckingOut)
        assertEquals("stok habis", state.checkoutError)
        assertFalse("Cart tidak boleh hilang saat checkout gagal", state.cartItems.isEmpty())
    }
}
