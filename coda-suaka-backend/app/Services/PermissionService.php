<?php

namespace App\Services;

use App\Models\User;
use Illuminate\Support\Collection;

class PermissionService
{
    /**
     * Check if a user has a specific permission.
     * Single source of truth: database role_permissions table.
     *
     * Tidak ada cache di level instance: PermissionService tidak didaftarkan
     * sebagai singleton, sehingga setiap app(PermissionService::class)
     * menghasilkan instance baru dan cache per-instance nyaris tidak pernah
     * terpakai — sementara bila dijadikan singleton, pencabutan permission
     * tidak akan ter-refresh. Query langsung via exists() dipilih karena
     * selalu benar dan konsisten.
     */
    public function userHasPermission(User $user, string $permission): bool
    {
        if ($user->role === null) {
            return false;
        }

        // Gunakan relationship yang sudah di-load jika ada, hindari query
        if ($user->relationLoaded('role') && $user->role->relationLoaded('permissions')) {
            return $user->role->permissions->contains('permission', $permission);
        }

        return $user->role->permissions()
            ->where('permission', $permission)
            ->exists();
    }

    /**
     * Check if a user has any of the given permissions.
     */
    public function userHasAnyPermission(User $user, array $permissions): bool
    {
        foreach ($permissions as $permission) {
            if ($this->userHasPermission($user, $permission)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get semua permissions untuk user dari database.
     */
    public function getUserPermissions(User $user): Collection
    {
        if ($user->role === null) {
            return collect();
        }

        return $user->role->permissions->pluck('permission');
    }

    /**
     * Get menu items for Karyawan dashboard based on role.
     * Returns only menu items that the user is allowed to see.
     */
    public function getKaryawanDashboardMenu(User $user): array
    {
        $permissions = $this->getUserPermissions($user)->toArray();

        $allMenuItems = [
            [
                'id' => 'kelola_karyawan',
                'label' => 'Kelola Karyawan',
                'icon' => 'PeopleAlt',
                'route' => 'kelola_karyawan',
                'permission' => 'manage:karyawan',
            ],
            [
                'id' => 'laporan_keuangan',
                'label' => 'Laporan Keuangan',
                'icon' => 'AccountBalance',
                'route' => 'laporan_keuangan',
                'permission' => 'view:keuangan',
            ],
            // [DINONAKTIFKAN SEMENTARA] Approval Keuangan — fitur advance, belum diaktifkan
            // [
            //     'id' => 'approval_keuangan',
            //     'label' => 'Approval Keuangan',
            //     'icon' => 'HowToReg',
            //     'route' => 'approval_keuangan',
            //     'permission' => 'manage:keuangan',
            // ],
            [
                'id' => 'riwayat_absensi',
                'label' => 'Riwayat Absensi',
                'icon' => 'FactCheck',
                'route' => 'riwayat_kehadiran',
                'permission' => null, // All logged-in users can see this
            ],
            [
                'id' => 'tugas_karyawan',
                'label' => 'Tugas Karyawan',
                'icon' => 'Assignment',
                'route' => 'penugasan',
                'permission' => 'view:penugasan',
            ],
            [
                'id' => 'pengajuan',
                'label' => 'Pengajuan',
                'icon' => 'Description',
                'route' => 'pengajuan',
                'permission' => 'manage:pengajuan',
            ],
            [
                'id' => 'kasir',
                'label' => 'Kasir',
                'icon' => 'PointOfSale',
                'route' => 'kasir',
                'permission' => 'view:kasir',
            ],
            [
                'id' => 'kelola_barang_jasa',
                'label' => 'Kelola Produk',
                'icon' => 'Inventory2',
                'route' => 'kelola_barang_jasa',
                'permission' => 'manage:kasir',
            ],
            [
                'id' => 'nota_pembelian',
                'label' => 'Nota Pembelian',
                'icon' => 'Receipt',
                'route' => 'nota_pembelian',
                'permission' => 'manage:kasir',
            ],
            [
                'id' => 'riwayat_nota',
                'label' => 'Riwayat Nota',
                'icon' => 'ReceiptLong',
                'route' => 'riwayat_nota',
                'permission' => 'view:kasir',
            ],
            // [DINONAKTIFKAN SEMENTARA] Audit Log — fitur advance, belum diaktifkan
            // [
            //     'id' => 'audit_log',
            //     'label' => 'Audit Log',
            //     'icon' => 'History',
            //     'route' => 'audit_log',
            //     'permission' => 'view:audit',
            // ],
        ];

        $menuItems = array_filter($allMenuItems, function ($item) use ($permissions) {
            if ($item['permission'] === null) {
                return true;
            }

            return in_array($item['permission'], $permissions, true);
        });

        return array_values($menuItems);
    }

    /**
     * Get additional content items for Karyawan dashboard.
     */
    public function getKaryawanAdditionalContent(User $user): array
    {
        return [
            [
                'id' => 'pelatihan',
                'label' => 'Pelatihan',
                'icon' => 'School',
                'route' => 'pelatihan',
            ],
            [
                'id' => 'penghargaan',
                'label' => 'Penghargaan',
                'icon' => 'EmojiEvents',
                'route' => 'penghargaan',
            ],
        ];
    }
}
