import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Plus, LogOut, Calendar, CheckCircle, Clock, Target } from 'lucide-react';
import { Button } from './ui/Button';
import { Card } from './ui/Card';
import { CreateAiTodoList } from './CreateAiTodoList';
import { TodoListDetail } from './TodoListDetail';
import { todoListApi } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import type { TodoList } from '../types/api';

export const Dashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [selectedTodoList, setSelectedTodoList] = useState<TodoList | null>(null);

  const { data: todoLists = [], isLoading } = useQuery({
    queryKey: ['todoLists', user?.id],
    queryFn: () => todoListApi.getAllTodoLists(user!.id),
    enabled: !!user?.id,
  });

  const handleCreateSuccess = () => {
    setShowCreateForm(false);
  };

  const handleTodoListClick = (todoList: TodoList) => {
    setSelectedTodoList(todoList);
  };

  const handleBackToDashboard = () => {
    setSelectedTodoList(null);
  };

  if (selectedTodoList) {
    return (
      <TodoListDetail 
        todoList={selectedTodoList}
        onBack={handleBackToDashboard}
      />
    );
  }

  if (showCreateForm) {
    return (
      <div className="min-h-screen p-6">
        <CreateAiTodoList 
          onSuccess={handleCreateSuccess}
          onCancel={() => setShowCreateForm(false)}
        />
      </div>
    );
  }

  return (
    <div className="min-h-screen">
      {/* Header */}
      <header className="border-b border-border-color bg-sidebar-bg">
        <div className="max-w-7xl mx-auto px-6 py-4">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-2xl font-bold text-primary-text">Dashboard</h1>
              <p className="text-secondary-text">Chào mừng {user?.username}!</p>
            </div>
            <div className="flex items-center gap-3">
              <Button
                variant="primary"
                icon={Plus}
                onClick={() => setShowCreateForm(true)}
              >
                Tạo list mới với AI
              </Button>
              <Button
                variant="icon"
                icon={LogOut}
                onClick={logout}
                title="Đăng xuất"
              />
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-6 py-8">
        {isLoading ? (
          <div className="flex items-center justify-center h-64">
            <div className="w-8 h-8 border-2 border-accent border-t-transparent rounded-full animate-spin" />
          </div>
        ) : todoLists.length === 0 ? (
          <div className="text-center py-16">
            <div className="mb-6">
              <Target className="mx-auto text-secondary-text" size={64} />
            </div>
            <h2 className="text-xl font-semibold text-primary-text mb-2">
              Chưa có to-do list nào
            </h2>
            <p className="text-secondary-text mb-6">
              Tạo danh sách công việc đầu tiên với sự hỗ trợ của AI
            </p>
            <Button
              variant="primary"
              icon={Plus}
              onClick={() => setShowCreateForm(true)}
            >
              Tạo list mới với AI
            </Button>
          </div>
        ) : (
          <div>
            <div className="mb-6">
              <h2 className="text-xl font-semibold text-primary-text mb-2">
                Danh sách mục tiêu của bạn
              </h2>
              <p className="text-secondary-text">
                Bạn có {todoLists.length} mục tiêu đang theo dõi
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {todoLists.map((todoList) => (
                <Card
                  key={todoList.id}
                  onClick={() => handleTodoListClick(todoList)}
                  className="hover:bg-gray-800 transition-colors cursor-pointer"
                >
                  <div className="mb-4">
                    <h3 className="font-semibold text-primary-text mb-2 line-clamp-2">
                      {todoList.title}
                    </h3>
                    <p className="text-secondary-text text-sm line-clamp-3">
                      {todoList.goal}
                    </p>
                  </div>

                  <div className="space-y-3">
                    {/* Progress Bar */}
                    <div>
                      <div className="flex justify-between text-sm mb-1">
                        <span className="text-secondary-text">Tiến độ</span>
                        <span className="text-accent">
                          {Math.round(todoList.completionPercentage)}%
                        </span>
                      </div>
                      <div className="w-full bg-gray-700 rounded-full h-2">
                        <div 
                          className="bg-accent h-2 rounded-full transition-all duration-300"
                          style={{ width: `${todoList.completionPercentage}%` }}
                        />
                      </div>
                    </div>

                    {/* Stats */}
                    <div className="grid grid-cols-3 gap-2 text-xs">
                      <div className="flex items-center gap-1 text-secondary-text">
                        <Calendar size={12} />
                        <span>{todoList.totalDays} ngày</span>
                      </div>
                      <div className="flex items-center gap-1 text-secondary-text">
                        <CheckCircle size={12} />
                        <span>{todoList.completedTasks}/{todoList.totalTasks}</span>
                      </div>
                      <div className="flex items-center gap-1 text-secondary-text">
                        <Clock size={12} />
                        <span>{todoList.taskDuration}p</span>
                      </div>
                    </div>
                  </div>
                </Card>
              ))}
            </div>
          </div>
        )}
      </main>
    </div>
  );
};