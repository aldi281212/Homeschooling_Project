
/*
 * ============================================================================
 * ILUSTRASI KONDISI BEFORE SERVICE (REKONSTRUKSI KONSEPTUAL)
 * BUKAN kode historis dan BUKAN kode yang pernah ada di project ini.
 * ============================================================================
 * Dibuat hanya untuk menunjukkan kondisi "Fat GUI" sesuai materi Pertemuan 9:
 * validasi, aturan/perhitungan bisnis, dan query SQL berada di satu event
 * listener GUI. Aturan di bawah disesuaikan dengan fitur registrasi akun
 * pada aplikasi Homeschooling (email unik, kata sandi 12-128 karakter,
 * harus memuat huruf dan angka, serta hash PBKDF2).
 *
 * File ini disimpan di dokumentasi_service/ilustrasi/, NOT di src/main/java,
 * sehingga tidak dikompilasi dan tidak dijalankan aplikasi.
 */
private void daftarActionPerformed(ActionEvent event) {
    Connection connection = null;
    try {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase(Locale.ROOT);
        char[] sandi = txtSandi.getPassword();

        // 1. VALIDASI LANGSUNG DI EVENT LISTENER GUI
        if (nama.isEmpty()) throw new Exception("Nama lengkap wajib diisi.");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new Exception("Format email tidak valid.");
        if (sandi.length < 12 || sandi.length > 128)
            throw new Exception("Kata sandi harus 12 sampai 128 karakter.");

        boolean huruf = false, angka = false;
        for (char c : sandi) { huruf |= Character.isLetter(c); angka |= Character.isDigit(c); }
        if (!huruf || !angka) throw new Exception("Kata sandi harus memuat huruf dan angka.");

        // 2. QUERY DATABASE LANGSUNG DI GUI
        connection = DriverManager.getConnection("jdbc:sqlite:homeschooling.db");
        PreparedStatement cek = connection.prepareStatement(
                "SELECT COUNT(*) FROM user_accounts WHERE email = ?");
        cek.setString(1, email);
        ResultSet hasil = cek.executeQuery();
        if (hasil.next() && hasil.getInt(1) > 0)
            throw new Exception("Email sudah terdaftar.");
        hasil.close();
        cek.close();

        // 3. PERHITUNGAN BISNIS + HASH JUGA DI GUI
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(sandi, salt, 210000);
        int skorKualitas = Math.min(100, (sandi.length - 12) * 2 + 20 + (angka ? 20 : 0));

        PreparedStatement simpan = connection.prepareStatement(
                "INSERT INTO user_accounts (id, name, email, password_hash, role) VALUES (?, ?, ?, ?, ?)");
        simpan.setString(1, UUID.randomUUID().toString());
        simpan.setString(2, nama);
        simpan.setString(3, email);
        simpan.setString(4, HexFormat.of().formatHex(salt) + ":" + HexFormat.of().formatHex(hash));
        simpan.setString(5, "SISWA");
        simpan.executeUpdate();
        simpan.close();

        JOptionPane.showMessageDialog(this,
                "Akun berhasil dibuat. Skor kualitas kata sandi: " + skorKualitas);
    } catch (Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Registrasi gagal", JOptionPane.ERROR_MESSAGE);
    } finally {
        if (connection != null) try { connection.close(); } catch (SQLException ignored) { }
    }
}
