# DC Siborong MT93 Bridge — tes penerimaan barcode

APK tahap pertama hanya menerima broadcast scanner dan menampilkan hasilnya. Belum mengirim data ke server dan belum mengubah alur FMS.

Broadcast diuji:
- Action: `nlscan.action.SCANNER_RESULT`
- Barcode extra utama: `SCAN_BARCODE1`
- Fallback: `SCAN_BARCODE2`

Build APK: buka tab Actions, jalankan workflow **Build MT93 Bridge APK**, lalu unduh artifact `dc-siborong-mt93-bridge-debug`.

Tes perangkat:
1. Instal dan buka APK Bridge.
2. Buka FMS lalu scan satu resi uji seperti biasa.
3. Kembali ke Bridge; hasil scan seharusnya muncul otomatis.
4. Cocokkan nomor yang tampil dengan barcode yang dipindai.

Jika tidak muncul, jangan ubah pengaturan FMS dulu. Kirim screenshot hasil tes dan pengaturan Broadcast Output.
