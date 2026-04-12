import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../shared/widgets/vibe_button.dart';
import '../../../shared/widgets/vibe_input_field.dart';
import '../../../shared/widgets/vibe_chip.dart';
import '../providers/auth_provider.dart';

/// Auth screen — toggle between Sign Up and Login.
class AuthScreen extends ConsumerStatefulWidget {
  const AuthScreen({super.key});

  @override
  ConsumerState<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends ConsumerState<AuthScreen> {
  bool _isLogin = false;

  // Controllers
  final _nameController = TextEditingController();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  final _ageController = TextEditingController();
  String _selectedIntent = 'BOTH';

  @override
  void dispose() {
    _nameController.dispose();
    _emailController.dispose();
    _passwordController.dispose();
    _ageController.dispose();
    super.dispose();
  }

  Future<void> _handleSubmit() async {
    final authNotifier = ref.read(authProvider.notifier);

    bool success;
    if (_isLogin) {
      success = await authNotifier.login(
        email: _emailController.text.trim(),
        password: _passwordController.text,
      );
    } else {
      success = await authNotifier.register(
        name: _nameController.text.trim(),
        email: _emailController.text.trim(),
        password: _passwordController.text,
        age: int.tryParse(_ageController.text) ?? 18,
        intent: _selectedIntent.toLowerCase(),
      );
    }

    if (success && mounted) {
      context.go('/feed');
    }
  }

  @override
  Widget build(BuildContext context) {
    final authState = ref.watch(authProvider);

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 24),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const SizedBox(height: 32),

              // "VIBE" wordmark
              Text(
                'VIBE',
                style: VibeTextStyles.displayLg.copyWith(
                  color: VibeColors.primary,
                ),
              ),

              const SizedBox(height: 24),

              // Tab toggle — Sign Up / Log In
              _buildTabToggle(),

              const SizedBox(height: 32),

              // Form
              if (_isLogin) _buildLoginForm() else _buildRegisterForm(),

              // Error container
              if (authState.error != null) ...[
                const SizedBox(height: 16),
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: VibeColors.errorContainer,
                    border: Border.all(color: VibeColors.error, width: 2),
                    borderRadius: BorderRadius.zero,
                  ),
                  child: Text(
                    authState.error!,
                    style: VibeTextStyles.bodySm.copyWith(
                      color: VibeColors.error,
                    ),
                  ),
                ),
              ],

              const SizedBox(height: 24),

              // Submit button
              SizedBox(
                width: double.infinity,
                child: VibeButton(
                  label: _isLogin ? 'LOG IN' : 'CREATE ACCOUNT',
                  onPressed: authState.isLoading ? null : _handleSubmit,
                  isLoading: authState.isLoading,
                ),
              ),

              // Forgot password (login only)
              if (_isLogin) ...[
                const SizedBox(height: 16),
                GestureDetector(
                  onTap: () {
                    // TODO: Forgot password flow
                  },
                  child: Text(
                    'Forgot password?',
                    style: VibeTextStyles.bodySm.copyWith(
                      color: VibeColors.primary,
                    ),
                  ),
                ),
              ],

              const SizedBox(height: 48),
            ],
          ),
        ),
      ),
    );
  }

  /// Tab toggle widget — shared-border tabs.
  Widget _buildTabToggle() {
    return Container(
      height: 48,
      decoration: BoxDecoration(
        border: Border.all(color: VibeColors.ink, width: 2),
        borderRadius: BorderRadius.zero,
      ),
      child: Row(
        children: [
          _buildTab('SIGN UP', !_isLogin, () {
            setState(() => _isLogin = false);
          }),
          _buildTab('LOG IN', _isLogin, () {
            setState(() => _isLogin = true);
          }),
        ],
      ),
    );
  }

  Widget _buildTab(String label, bool isActive, VoidCallback onTap) {
    return Expanded(
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          color: isActive ? VibeColors.ink : VibeColors.background,
          child: Center(
            child: Text(
              label,
              style: VibeTextStyles.headlineSm.copyWith(
                fontSize: 14,
                color: isActive ? VibeColors.background : VibeColors.ink,
              ),
            ),
          ),
        ),
      ),
    );
  }

  /// Register form.
  Widget _buildRegisterForm() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        VibeInputField(
          label: 'Full Name',
          hint: 'Enter your name',
          controller: _nameController,
        ),
        const SizedBox(height: 20),
        VibeInputField(
          label: 'Email',
          hint: 'you@example.com',
          controller: _emailController,
          keyboardType: TextInputType.emailAddress,
        ),
        const SizedBox(height: 20),
        VibeInputField(
          label: 'Password',
          hint: 'Min 8 characters',
          controller: _passwordController,
          isPassword: true,
        ),
        const SizedBox(height: 20),
        VibeInputField(
          label: 'Age',
          hint: '21',
          controller: _ageController,
          keyboardType: TextInputType.number,
        ),
        const SizedBox(height: 20),

        // Intent selection
        Text(
          'WHAT ARE YOU LOOKING FOR?',
          style: VibeTextStyles.labelMd,
        ),
        const SizedBox(height: 8),
        Row(
          children: [
            VibeChip(
              label: 'DATING',
              isSelected: _selectedIntent == 'DATING',
              onTap: () => setState(() => _selectedIntent = 'DATING'),
            ),
            const SizedBox(width: 8),
            VibeChip(
              label: 'FRIENDS',
              isSelected: _selectedIntent == 'FRIENDS',
              onTap: () => setState(() => _selectedIntent = 'FRIENDS'),
            ),
            const SizedBox(width: 8),
            VibeChip(
              label: 'BOTH',
              isSelected: _selectedIntent == 'BOTH',
              onTap: () => setState(() => _selectedIntent = 'BOTH'),
            ),
          ],
        ),
      ],
    );
  }

  /// Login form.
  Widget _buildLoginForm() {
    return Column(
      children: [
        VibeInputField(
          label: 'Email',
          hint: 'you@example.com',
          controller: _emailController,
          keyboardType: TextInputType.emailAddress,
        ),
        const SizedBox(height: 20),
        VibeInputField(
          label: 'Password',
          hint: 'Enter your password',
          controller: _passwordController,
          isPassword: true,
        ),
      ],
    );
  }
}
