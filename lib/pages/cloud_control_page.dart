import 'package:flutter/material.dart';
import 'package:home_widget/home_widget.dart';

class CloudChatControlPage extends StatefulWidget {
  const CloudChatControlPage({super.key});

  @override
  State<CloudChatControlPage> createState() => _CloudChatControlPageState();
}

class _CloudChatControlPageState extends State<CloudChatControlPage> {
  final TextEditingController _nameController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _loadSavedName();
  }

  void _loadSavedName() {
    HomeWidget.getWidgetData<String>('user_name', defaultValue: '').then((value) {
      if (value != null && value.isNotEmpty) {
        setState(() => _nameController.text = value);
      }
    });
  }

  void _saveName() async {
    String inputName = _nameController.text.trim();
    
    // Simpan data ke HomeWidget
    await HomeWidget.saveWidgetData<String>('user_name', inputName);
    await HomeWidget.updateWidget(name: 'CloudChatWidgetProvider');
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          behavior: SnackBarBehavior.floating,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
          backgroundColor: const Color(0xFF0077B6),
          content: Text(
            inputName.isEmpty 
              ? 'Nama dikosongkan.' 
              : 'Halo $inputName! Nama berhasil diperbarui di widget.',
          ),
        ),
      );
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      // Background gradasi agar tidak flat
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Color(0xFFF0F8FF), Color(0xFFE0F2FE)],
        ),
      ),
      child: Scaffold(
        backgroundColor: Colors.transparent, // Mengikuti warna Container
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 24.0, vertical: 30.0),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                // --- Header ---
                const Text(
                  "Cloud Control",
                  style: TextStyle(
                    fontSize: 26,
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF0077B6),
                    letterSpacing: 1.0,
                  ),
                ),
                const SizedBox(height: 10),
                Text(
                  "Personalisasi sapaan widget awanmu",
                  style: TextStyle(color: Colors.blueGrey.shade400, fontSize: 14),
                ),
                
                const SizedBox(height: 40),

                // --- Avatar Section dengan Lingkaran Dekoratif ---
                Stack(
                  alignment: Alignment.center,
                  children: [
                    Container(
                      width: 160,
                      height: 160,
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.5),
                        shape: BoxShape.circle,
                      ),
                    ),
                    Image.asset(
                      'assets/avatar_awan.png',
                      width: 130,
                      height: 130,
                      fit: BoxFit.contain,
                    ),
                  ],
                ),
                
                const SizedBox(height: 40),

                // --- Input Card ---
                Container(
                  padding: const EdgeInsets.all(24),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(30),
                    boxShadow: [
                      BoxShadow(
                        color: const Color(0xFF00B4D8).withOpacity(0.1),
                        blurRadius: 25,
                        offset: const Offset(0, 10),
                      ),
                    ],
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        "Nama Panggilan",
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          color: Color(0xFF0077B6),
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextField(
                        controller: _nameController,
                        style: const TextStyle(fontWeight: FontWeight.w600),
                        decoration: InputDecoration(
                          hintText: "Masukkan namamu...",
                          prefixIcon: const Icon(Icons.edit_rounded, color: Color(0xFF90E0EF)),
                          filled: true,
                          fillColor: const Color(0xFFF8FCFF),
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(15),
                            borderSide: const BorderSide(color: Color(0xFFCAF0F8)),
                          ),
                          enabledBorder: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(15),
                            borderSide: const BorderSide(color: Color(0xFFCAF0F8)),
                          ),
                        ),
                      ),
                      const SizedBox(height: 25),
                      SizedBox(
                        width: double.infinity,
                        height: 55,
                        child: ElevatedButton.icon(
                          onPressed: _saveName,
                          icon: const Icon(Icons.sync_rounded),
                          label: const Text(
                            "Simpan nama ini",
                            style: TextStyle(fontSize: 15, fontWeight: FontWeight.bold),
                          ),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: const Color(0xFF00B4D8),
                            foregroundColor: Colors.white,
                            elevation: 0,
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(15),
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 30),
                
                // --- Footer Info ---
                Icon(Icons.info_outline_rounded, color: Colors.blueGrey.shade300, size: 20),
                const SizedBox(height: 8),
                Text(
                  "kamu bisa mengedit nama jika kamu mau,nama ini akan di panggil oleh si awan.jika tidak terpanggil refresh widget",
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    fontSize: 12,
                    color: Colors.blueGrey.shade400,
                    fontStyle: FontStyle.italic,
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}