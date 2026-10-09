<?php

namespace App\Http\Controllers;

use App\Models\paket;
use App\Traits\ApiResponse;

class PaketController extends Controller
{
    use ApiResponse;

    public function __construct()
    {
        $this->authorizeResource(paket::class, 'paket');
    }

    /**
     * GET /api/pakets
     * Semua paket aktif
     */
    public function index()
    {
        $pakets = paket::where('is_active', true)->orderBy('harga', 'asc')->get();

        return $this->success($pakets);
    }

    /**
     * GET /api/pakets/{paket}
     */
    public function show(paket $paket)
    {
        return $this->success($paket);
    }
}
