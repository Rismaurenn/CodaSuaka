<?php

return [
    /*
    |--------------------------------------------------------------------------
    | Konfigurasi Keuangan — CodaSuaka
    |--------------------------------------------------------------------------
    */

    'approval' => [
        /*
        | Aktifkan workflow approval transaksi.
        */
        'enabled' => env('APPROVAL_ENABLED', true),

        /*
        | Threshold nominal — transaksi dengan nominal >= threshold
        | memerlukan approval atasan.
        */
        'threshold_nominal' => env('APPROVAL_THRESHOLD', 1000000),

        /*
        | Tipe transaksi yang perlu approval.
        | 'masuk' | 'keluar' | ['masuk', 'keluar']
        */
        'tipe_perlu_approval' => ['keluar'],

        /*
        | Blokir self-approval untuk role selain Owner.
        |
        | true  = pemeriksa yang sama dengan pengaju DILARANG menyetujui/menolak
        |         transaksinya sendiri, KECUALI role Owner (Owner selalu boleh
        |         memproses pengajuannya sendiri — lihat keputusan bisnis: pada
        |         instansi kecil hanya Owner yang punya izin approve:keuangan).
        | false = izinkan semua role melakukan self-approval (blokir dimatikan
        |         sepenuhnya).
        */
        'self_approval_bukan_pemilik' => env('APPROVAL_SELF_BLOCK_NON_OWNER', true),
    ],

    /*
    |--------------------------------------------------------------------------
    | Cuti Tahunan
    |--------------------------------------------------------------------------
    */
    'cuti' => [
        /*
        | Kuota cuti tahunan default untuk setiap karyawan baru (hari).
        | Di-reset otomatis di awal tahun jika menggunakan scheduler.
        */
        'kuota_tahunan_default' => (int) env('CUTI_KUOTA_TAHUNAN_DEFAULT', 12),
    ],
];
