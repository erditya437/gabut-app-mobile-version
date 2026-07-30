import 'package:flutter/material.dart';
// import 'package:home_widget/home_widget.dart'; // Aktifkan jika sudah setup widget

class MoodTrackerPage extends StatefulWidget {
  const MoodTrackerPage({super.key});

  @override
  State<MoodTrackerPage> createState() => _MoodTrackerPageState();
}

class _MoodTrackerPageState extends State<MoodTrackerPage> {
  String _quoteMessage = "Bagaimana perasaanmu hari ini?";
  String _selectedMood = "";

  final Map<String, List<String>> _moodData = {
    "happy": ["Ceria", "Keren! Pertahankan aura positifmu hari ini!", "assets/awan_ceria.png"],
    "sad": ["Sendu", "Semangat ya! Badai pasti berlalu.", "assets/awan_sedih.png"],
    "angry": ["Panas", "Tarik napas dalam-dalam, hembuskan...", "assets/awan_marah.png"],
    "sleepy": ["Low Batt", "Istirahat gih. Skripsi jangan ditinggal kelamaan wkwk.", "assets/awan_bosen.png"]
  };

  void _selectMood(String moodKey) {
    setState(() {
      _selectedMood = moodKey;
      _quoteMessage = _moodData[moodKey]![1];
    });
    // HomeWidget.saveWidgetData<String>('user_mood', moodKey);
    // HomeWidget.updateWidget(name: 'MoodWidgetProvider');
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Color(0xFFF0F8FF), Color(0xFFE0F2FE)],
        ),
      ),
      child: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24.0, vertical: 20.0),
          child: Column(
            children: [
              const SizedBox(height: 15),
              _buildHeader(),
              const Spacer(),
              _buildQuoteCard(),
              const SizedBox(height: 50),
              _buildMoodSelector(),
              const Spacer(),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildHeader() {
    return const Column(
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(Icons.auto_awesome, color: Color(0xFF00B4D8), size: 20),
            SizedBox(width: 8),
            Text("Daily Mood", style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Color(0xFF0077B6))),
            SizedBox(width: 8),
            Icon(Icons.auto_awesome, color: Color(0xFF00B4D8), size: 20),
          ],
        ),
        Text("Catat dan ekspresikan harimu di sini", style: TextStyle(fontSize: 13, color: Colors.blueGrey)),
      ],
    );
  }

  Widget _buildQuoteCard() {
    return Stack(
      clipBehavior: Clip.none,
      children: [
        AnimatedContainer(
          duration: const Duration(milliseconds: 400),
          width: double.infinity,
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 28),
          decoration: BoxDecoration(
            color: Colors.white,
            borderRadius: BorderRadius.circular(24),
            boxShadow: [BoxShadow(color: const Color(0xFF00B4D8).withOpacity(0.08), blurRadius: 20)],
            border: Border.all(color: const Color(0xFFCAF0F8), width: 1.5),
          ),
          child: Text(_quoteMessage, textAlign: TextAlign.center, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w600, color: Color(0xFF03045E))),
        ),
        const Positioned(top: -15, left: 0, right: 0, child: Center(child: CircleAvatar(radius: 15, backgroundColor: Color(0xFF90E0EF), child: Icon(Icons.format_quote_rounded, color: Colors.white, size: 18)))),
      ],
    );
  }

  Widget _buildMoodSelector() {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
      children: _moodData.keys.map((moodKey) {
        final isSelected = _selectedMood == moodKey;
        return Column(
          children: [
            InkWell(
              onTap: () => _selectMood(moodKey),
              child: AnimatedScale(
                scale: isSelected ? 1.15 : 1.0,
                duration: const Duration(milliseconds: 300),
                child: Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    shape: BoxShape.circle,
                    border: Border.all(color: isSelected ? Colors.blue : Colors.transparent, width: 2),
                  ),
                  child: Image.asset(_moodData[moodKey]![2], width: 52, height: 52),
                ),
              ),
            ),
            const SizedBox(height: 10),
            Text(_moodData[moodKey]![0], style: TextStyle(fontWeight: isSelected ? FontWeight.bold : FontWeight.normal)),
          ],
        );
      }).toList(),
    );
  }
}