import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { LogIn, UserPlus } from 'lucide-react';
import { Button } from './ui/Button';
import { Input } from './ui/Input';
import { Card } from './ui/Card';
import { authApi } from '../services/api';
import type { LoginRequest, RegisterRequest } from '../types/api';
import { useAuth } from '../contexts/AuthContext';

export const LoginForm: React.FC = () => {
  const { login } = useAuth();
  const [isLogin, setIsLogin] = useState(true);
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: ''
  });
  const [errors, setErrors] = useState<Record<string, string>>({});

  const loginMutation = useMutation({
    mutationFn: (data: LoginRequest) => authApi.login(data),
    onSuccess: (response) => {
      if (response.success && response.userId) {
        login({
          id: response.userId,
          username: response.username!,
          email: response.email!
        });
      }
    },
    onError: () => {
      setErrors({ general: 'Đăng nhập thất bại. Vui lòng kiểm tra lại thông tin.' });
    }
  });

  const registerMutation = useMutation({
    mutationFn: (data: RegisterRequest) => authApi.register(data),
    onSuccess: (response) => {
      if (response.success && response.userId) {
        login({
          id: response.userId,
          username: response.username!,
          email: formData.email
        });
      }
    },
    onError: () => {
      setErrors({ general: 'Đăng ký thất bại. Username hoặc email có thể đã tồn tại.' });
    }
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErrors({});

    if (!formData.username || !formData.password) {
      setErrors({ general: 'Vui lòng điền đầy đủ thông tin' });
      return;
    }

    if (isLogin) {
      loginMutation.mutate({
        username: formData.username,
        password: formData.password
      });
    } else {
      if (!formData.email) {
        setErrors({ general: 'Vui lòng điền đầy đủ thông tin' });
        return;
      }
      registerMutation.mutate({
        username: formData.username,
        email: formData.email,
        password: formData.password
      });
    }
  };

  const handleInputChange = (field: string, value: string) => {
    setFormData(prev => ({ ...prev, [field]: value }));
    if (errors.general) {
      setErrors({});
    }
  };

  const isLoading = loginMutation.isPending || registerMutation.isPending;

  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <Card className="w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-2xl font-bold text-primary-text mb-2">
            AI Todo List
          </h1>
          <p className="text-secondary-text">
            {isLogin ? 'Đăng nhập vào tài khoản' : 'Tạo tài khoản mới'}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <Input
            label="Tên đăng nhập"
            type="text"
            value={formData.username}
            onChange={(e) => handleInputChange('username', e.target.value)}
            placeholder="Nhập tên đăng nhập"
            required
          />

          {!isLogin && (
            <Input
              label="Email"
              type="email"
              value={formData.email}
              onChange={(e) => handleInputChange('email', e.target.value)}
              placeholder="Nhập email"
              required
            />
          )}

          <Input
            label="Mật khẩu"
            type="password"
            value={formData.password}
            onChange={(e) => handleInputChange('password', e.target.value)}
            placeholder="Nhập mật khẩu"
            required
          />

          {errors.general && (
            <p className="text-red-500 text-sm text-center">{errors.general}</p>
          )}

          <Button
            type="submit"
            variant="primary"
            loading={isLoading}
            className="w-full"
            icon={isLogin ? LogIn : UserPlus}
          >
            {isLogin ? 'Đăng nhập' : 'Đăng ký'}
          </Button>
        </form>

        <div className="mt-6 text-center">
          <button
            type="button"
            onClick={() => setIsLogin(!isLogin)}
            className="text-accent hover:text-accent-hover transition-colors"
          >
            {isLogin ? 'Chưa có tài khoản? Đăng ký' : 'Đã có tài khoản? Đăng nhập'}
          </button>
        </div>
      </Card>
    </div>
  );
};