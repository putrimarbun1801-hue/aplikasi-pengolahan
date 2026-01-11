package com.example.pengolahantbs.api

import com.example.pengolahantbs.model.GetAllDigesterResponse
import com.example.pengolahantbs.model.GetAllJumlahJamKerjaResponse
import com.example.pengolahantbs.model.GetAllOilpurifierResponse
import com.example.pengolahantbs.model.GetAllPengolahanResponse
import com.example.pengolahantbs.model.GetAllRebusanResponse
import com.example.pengolahantbs.model.GetAllRestanLoriResponse
import com.example.pengolahantbs.model.GetAllScrewpressResponse
import com.example.pengolahantbs.model.GetAllSludgesuperatorResponse
import com.example.pengolahantbs.model.JamKerjaResponse
import com.example.pengolahantbs.model.RekapPengolahanResponse
import com.example.pengolahantbs.model.ResponseMessage
import com.example.pengolahantbs.model.RestanLoriResponse
import com.example.pengolahantbs.model.Role
import com.example.pengolahantbs.model.TotalRestanResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {
    // Fetching Role / Ambil data Role
    @GET("get_roles.php")
    fun getRoles(): Call<List<Role>>

    @GET("get_all_rebusan.php")
    suspend fun getAllRebusan(): GetAllRebusanResponse

    @GET("digester/get_all_digester.php")
    suspend fun getAllDigester(): GetAllDigesterResponse

    @GET("screw_press/get_all_screw_press.php")
    suspend fun getAllScrew_press() : GetAllScrewpressResponse

    @GET("sludge_superator/get_all_sludge_superator.php")
    suspend fun getAllsludge_superator() : GetAllSludgesuperatorResponse

    @GET("oil_purifier/get_all_oil_purifier.php")
    suspend fun getAlloil_purifier() : GetAllOilpurifierResponse

    @GET("Jumlah_Jam_Kerja/get_all_jumlah_jam_kerja.php")
    suspend fun getAllJumlahJamKerja(): GetAllJumlahJamKerjaResponse

    @GET("Restan_Lori/get_all_Restan_Lori.php")
    suspend fun getAllRestanLori(): GetAllRestanLoriResponse

    @GET("Pengolahan/get_all_pengolahan.php")
    suspend fun getAllPengolahan(): GetAllPengolahanResponse

    // Register / Insert Data User
    @FormUrlEncoded
    @POST("register_user.php")
    fun registerUser(
        @Field("nama") nama: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("idrole") idrole: Int
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("update_user.php")
    fun updateUserProfile(
        @Field("id_user") userId: Int,
        @Field("nama") nama: String,
        @Field("email") email: String,
        @Field("nohp") nohp: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("login_user.php")
    fun loginUser(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("check_email.php")
    fun checkEmail(
        @Field("email") email: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("update_password.php")
    fun updatePassword(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<ResponseMessage>

    @Multipart
    @POST("insert_rebusan.php")
    fun saveRebusan(
        @Part("tanggal") tanggal: RequestBody,
        @Part("jam") jam: RequestBody,
        @Part file: MultipartBody.Part
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("digester/store.php")
    fun saveDigester(
        @Field("unitNo") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("startStop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("tekananUap") tekananUap: String,
        @Field("temperaturMesin") temperaturMesin: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatanKejadianPenting") catatanKejadianPenting: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Screw_Press/store.php")
    fun saveScrew_Press(
        @Field("unitNo") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("startStop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperaturAir") temperaturAir: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatanKejadianPenting") catatanKejadianPenting: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Sludge_Superator/store.php")
    fun saveSludge_Superator(
        @Field("unitNo") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("startStop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperatureAir") temperatureAir: String,
        @Field("temperatureLumpur") temperatureLumpur: String,
        @Field("temperatureMKS") temperatureMKS: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatanKejadianPenting") catatanKejadianPenting: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Oil_Purifier/store.php")
    fun saveOil_Purifer(
        @Field("unitNo") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("startStop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperaturMKS") temperaturMKS: String,
        @Field("temperaturOilTank") temperaturOilTank: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatanKejadianPenting") catatanKejadianPenting: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Restan_Lori/store.php")
    fun saveRestanLori(
        @Field("tanggal") tanggal: String,
        @Field("restansiang") restansiang: String,
        @Field("restanasumsisiang") restanasumsisiang: String,
        @Field("restanmalam") restanmalam: String,
        @Field("restanasumsimalam") restanasumsimalam: String,
        @Field("dalamrebusan") dalamrebusan: String,
        @Field("belakangrebusan") belakangrebusan: String,
        @Field("restanrebusan") restanrebusan: String,
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Jumlah_Jam_Kerja/store.php")
    fun saveJumlahJamkerja(
        @Field("tanggal") tanggal: String,
        @Field("start") start: String,
        @Field("stop") stop: String,
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Pengolahan/store.php")
    fun savePengolahan(
        @Field("tanggal") tanggal: String,
        @Field("tbsolah") tbsDiolah: String,
        @Field("restan") restan: String,
        @Field("kapasitasolah") kapasitasOlah: String,
    ): Call<ResponseMessage>

    @POST("Pengolahan/hapus_pengolahan.php")
    @FormUrlEncoded
    suspend fun hapusPengolahan(
        @Field("id_pengolahan") id: Int
    ): ResponseMessage

    @POST("Jumlah_Jam_Kerja/hapus_jumlah_jam_kerja.php")
    @FormUrlEncoded
    suspend fun hapusJumlahJamKerja(
        @Field("id_Jumlah_Jam_Kerja") id: Int
    ): ResponseMessage

    @POST("Restan_Lori/hapus_restan_lori.php")
    @FormUrlEncoded
    suspend fun hapusrestanlori(
        @Field("id_Restan_Lori") id: Int
    ): ResponseMessage

    @POST("Oil_purifier/hapus_oil_purifier.php")
    @FormUrlEncoded
    suspend fun hapusOilpurifier(
        @Field("id_Oil_purifier") id: Int
    ): ResponseMessage

    @POST("Digester/hapus_Digester.php")
    @FormUrlEncoded
    suspend fun hapusDigester(
        @Field("id_Digester") id: Int
    ): ResponseMessage

    @POST("Screw_press/hapus_Screw_press.php")
    @FormUrlEncoded
    suspend fun hapusScrewpress(
        @Field("id_Screw_Press") id: Int
    ): ResponseMessage

    @POST("Sludge_superator/hapus_Sludge_superator.php")
    @FormUrlEncoded
    suspend fun hapusSludgesuperator(
        @Field("id_Sludge_Superator") id: Int
    ): ResponseMessage

    @POST("hapus_rebusan.php")
    @FormUrlEncoded
    suspend fun hapusRebusan(
        @Field("id_rebusan") id: Int
    ): ResponseMessage

    @FormUrlEncoded
    @POST("Pengolahan/update_pengolahan.php")
    fun updatePengolahan(
        @Field("id_pengolahan") id: Int,
        @Field("TBS_Diolah") tbs: String,
        @Field("Restan") restan: String,
        @Field("Kapasitas_Olah") kapasitas: String
    ): Call<ResponseMessage>

    @GET("get_total_restan_diolah.php")
    fun getTotalRestanDiolah(
        @Query("tanggal") tanggal: String
    ): Call<TotalRestanResponse>

    @GET("get_jam_kerja.php")
    fun getJamKerja(
        @Query("tanggal") tanggal: String
    ): Call<JamKerjaResponse>

    @GET("get_restan_lori.php")
    fun getRestanLori(
        @Query("tanggal") tanggal: String
    ): Call<RestanLoriResponse>

    @GET("get_data_pengolahan.php")
    fun getDataPengolahan(
        @Field("tanggal") tanggal: String,
        @Field("tbsolah") tbsolah: String,
        @Field("restan") restan: String,
        @Field("kapasitasolah") kapasitasolah: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Digester/update_digester.php")
    fun updateDigester(
        @Field("id_digester") idDigester: Int,
        @Field("unit_no") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("start_stop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("tekanan_uap") tekananUap: String,
        @Field("temperatur_mesin") temperaturMesin: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatan") catatan: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Screw_press/update_Screw_press.php")
    fun updatescrewpress(
        @Field("id_screw_press") idScrewpress: Int,
        @Field("unit_no") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("start_stop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperatur_air") temperaturAir: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatan") catatan: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Sludge_superator/update_Sludge_superator.php")
    fun updatesludgesuperator(
        @Field("id_sludge_superator") idSludgeSuperator: Int,
        @Field("unit_no") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("start_stop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperatur_air") temperaturAir: String,
        @Field("temperature_lumpur") temperatureLumpur: String,
        @Field("temperature_MKS") temperatureMKS: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatan") catatan: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Oil_purifier/update_Oil_purifier.php")
    fun updateoilpurifier(
        @Field("id_oil_purifier") idOilpurifier: Int,
        @Field("unit_no") unitNo: String,
        @Field("tanggal") tanggal: String,
        @Field("start_stop") startStop: String,
        @Field("shift") shift: String,
        @Field("jam") jam: String,
        @Field("temperatur_MKS") temperaturMKS: String,
        @Field("temperatur_OilTank") temperaturOilTank: String,
        @Field("kapasitas") kapasitas: String,
        @Field("beban") beban: String,
        @Field("keterangan") keterangan: String,
        @Field("catatan") catatan: String
    ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Jumlah_Jam_Kerja/update_jumlah_jam_kerja.php")
    fun updateJumlahJamKerja(
        @Field("id_Jumlah_Jam_Kerja") idJumlahJamKerja: Int,
        @Field("tanggal") tanggal: String,
        @Field("start") start: String,
        @Field("stop") stop: String
        ): Call<ResponseMessage>

    @FormUrlEncoded
    @POST("Restan_Lori/update_Restan_Lori.php")
    fun updateRestanLori(
        @Field("id_Restan_Lori") idRestanLori: Int,
        @Field("tanggal") tanggal: String,
        @Field("restansiang") restansiang: String,
        @Field("restanasumsisiang") restanasumsisiang: String,
        @Field("restanmalam") restanmalam: String,
        @Field("restanasumsimalam") restanasumsimalam: String,
        @Field("dalamrebusan") dalamrebusan: String,
        @Field("belakangrebusan") belakangrebusan: String,
        @Field("restanrebusan") restan: String
    ): Call<ResponseMessage>

    @GET("rekap_pengolahan.php")
    fun getRekapPengolahan(
        @Query("bulan") bulan: String,
        @Query("tahun") tahun: String
    ): Call<RekapPengolahanResponse>

}