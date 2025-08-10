import React, { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Sparkles, Calendar, Clock, Target } from 'lucide-react';
import { Button } from './ui/Button';
import { Input } from './ui/Input';
import { Card } from './ui/Card';
import { todoListApi } from '../services/api';
import type { CreateAiTodoListRequest } from '../types/api';
import { useAuth } from '../contexts/AuthContext';

interface CreateAiTodoListProps {
  onSuccess?: () => void;
  onCancel?: () => void;
}

export const CreateAiTodoList: React.FC<CreateAiTodoListProps> = ({ onSuccess, onCancel }) => {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  
  const [formData, setFormData] = useState<CreateAiTodoListRequest>({
    goal: '',
    totalDays: 30,
    taskDuration: 30
  });
  
  const [errors, setErrors] = useState<Record<string, string>>({});

  const createTodoListMutation = useMutation({
    mutationFn: (data: CreateAiTodoListRequest) => todoListApi.createAiTodoList(data, user!.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['todoLists'] });
      onSuccess?.();
    },
    onError: (error) => {
      console.error('Failed to create AI todo list:', error);
    }
  });

  const validateForm = (): boolean => {
    const newErrors: Record<string, string> = {};
    
    if (!formData.goal.trim()) {
      newErrors.goal = 'Mục tiêu là bắt buộc';
    }
    
    if (formData.totalDays < 1 || formData.totalDays > 365) {
      newErrors.totalDays = 'Số ngày phải từ 1 đến 365';
    }
    
    if (formData.taskDuration < 15 || formData.taskDuration > 480) {
      newErrors.taskDuration = 'Thời lượng task phải từ 15 phút đến 8 giờ';
    }
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (validateForm()) {
      createTodoListMutation.mutate(formData);
    }
  };

  const handleInputChange = (field: keyof CreateAiTodoListRequest, value: string | number) => {
    setFormData(prev => ({ ...prev, [field]: value }));
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: '' }));
    }
  };

  const taskDurationOptions = [
    { value: 15, label: '15 phút' },
    { value: 30, label: '30 phút' },
    { value: 45, label: '45 phút' },
    { value: 60, label: '1 giờ' },
    { value: 90, label: '1.5 giờ' },
    { value: 120, label: '2 giờ' }
  ];

  return (
    <Card className="max-w-2xl mx-auto">
      <div className="flex items-center gap-3 mb-6">
        <div className="p-2 bg-accent rounded-lg">
          <Sparkles className="text-white" size={24} />
        </div>
        <div>
          <h2 className="text-xl font-semibold text-primary-text">Tạo To-Do List với AI</h2>
          <p className="text-secondary-text">AI sẽ giúp bạn phân rã mục tiêu thành các task cụ thể</p>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="space-y-6">
        <div>
          <div className="flex items-center gap-2 mb-2">
            <Target size={18} className="text-accent" />
            <label className="text-sm font-medium text-primary-text">Mục tiêu chính</label>
          </div>
          <textarea
            className="w-full bg-gray-900 border border-neutral-700 text-primary-text text-base rounded-lg py-3 px-4 focus:ring-2 focus:ring-blue-600 focus:border-transparent focus:outline-none resize-none"
            rows={3}
            placeholder="Ví dụ: Học ReactJS từ cơ bản đến nâng cao, Chuẩn bị cho chuyến đi Đà Lạt, Tập luyện để chạy 5km..."
            value={formData.goal}
            onChange={(e) => handleInputChange('goal', e.target.value)}
          />
          {errors.goal && <p className="mt-1 text-sm text-red-500">{errors.goal}</p>}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <div className="flex items-center gap-2 mb-2">
              <Calendar size={18} className="text-accent" />
              <label className="text-sm font-medium text-primary-text">Số ngày hoàn thành</label>
            </div>
            <Input
              type="number"
              min="1"
              max="365"
              value={formData.totalDays.toString()}
              onChange={(e) => handleInputChange('totalDays', parseInt(e.target.value) || 1)}
              error={errors.totalDays}
            />
          </div>

          <div>
            <div className="flex items-center gap-2 mb-2">
              <Clock size={18} className="text-accent" />
              <label className="text-sm font-medium text-primary-text">Thời lượng mỗi task</label>
            </div>
            <select
              className="w-full bg-gray-900 border border-neutral-700 text-primary-text text-base rounded-lg py-2 px-4 focus:ring-2 focus:ring-blue-600 focus:border-transparent focus:outline-none"
              value={formData.taskDuration}
              onChange={(e) => handleInputChange('taskDuration', parseInt(e.target.value))}
            >
              {taskDurationOptions.map(option => (
                <option key={option.value} value={option.value} className="bg-gray-900">
                  {option.label}
                </option>
              ))}
            </select>
            {errors.taskDuration && <p className="mt-1 text-sm text-red-500">{errors.taskDuration}</p>}
          </div>
        </div>

        <div className="flex gap-3 pt-4">
          <Button
            type="submit"
            variant="primary"
            loading={createTodoListMutation.isPending}
            className="flex-1"
          >
            Tạo với AI
          </Button>
          {onCancel && (
            <Button
              type="button"
              variant="secondary"
              onClick={onCancel}
            >
              Hủy
            </Button>
          )}
        </div>
      </form>
    </Card>
  );
};