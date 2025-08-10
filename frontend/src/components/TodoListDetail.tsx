import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Calendar, CheckCircle, Clock, Play, Check } from 'lucide-react';
import { Button } from './ui/Button';
import { Card } from './ui/Card';
import { Timer } from './Timer';
import { todoListApi, todoApi } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import { TodoStatus } from '../types/api';
import type { TodoList, Todo } from '../types/api';

interface TodoListDetailProps {
  todoList: TodoList;
  onBack: () => void;
}

export const TodoListDetail: React.FC<TodoListDetailProps> = ({ todoList, onBack }) => {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [selectedDay, setSelectedDay] = useState(1);
  const [activeTask, setActiveTask] = useState<Todo | null>(null);

  const { data: todosForDay = [] } = useQuery({
    queryKey: ['todosByDay', todoList.id, selectedDay],
    queryFn: () => todoListApi.getTodosByDay(todoList.id, selectedDay, user!.id),
    enabled: !!user?.id,
  });

  const updateTodoMutation = useMutation({
    mutationFn: ({ todoId, updates }: { todoId: number; updates: { status: TodoStatus } }) =>
      todoApi.updateTodo(todoId, updates, user!.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['todosByDay'] });
      queryClient.invalidateQueries({ queryKey: ['todoLists'] });
    },
  });

  const handleTaskComplete = (todo: Todo) => {
    updateTodoMutation.mutate({
      todoId: todo.id,
      updates: { status: TodoStatus.COMPLETED }
    });
    setActiveTask(null);
  };

  const handleTaskStart = (todo: Todo) => {
    setActiveTask(todo);
    updateTodoMutation.mutate({
      todoId: todo.id,
      updates: { status: TodoStatus.IN_PROGRESS }
    });
  };

  const handleTimerComplete = () => {
    if (activeTask) {
      handleTaskComplete(activeTask);
    }
  };

  const getDayOptions = () => {
    return Array.from({ length: todoList.totalDays }, (_, i) => i + 1);
  };

  const getStatusColor = (status: TodoStatus) => {
    switch (status) {
      case TodoStatus.COMPLETED:
        return 'text-green-400';
      case TodoStatus.IN_PROGRESS:
        return 'text-yellow-400';
      default:
        return 'text-secondary-text';
    }
  };

  const getStatusIcon = (status: TodoStatus) => {
    switch (status) {
      case TodoStatus.COMPLETED:
        return CheckCircle;
      case TodoStatus.IN_PROGRESS:
        return Clock;
      default:
        return Clock;
    }
  };

  return (
    <div className="min-h-screen">
      {/* Header */}
      <header className="border-b border-border-color bg-sidebar-bg">
        <div className="max-w-7xl mx-auto px-6 py-4">
          <div className="flex items-center gap-4">
            <Button
              variant="icon"
              icon={ArrowLeft}
              onClick={onBack}
            />
            <div className="flex-1">
              <h1 className="text-xl font-semibold text-primary-text">{todoList.title}</h1>
              <p className="text-secondary-text text-sm">{todoList.goal}</p>
            </div>
            <div className="text-right">
              <div className="text-sm text-secondary-text">Tiến độ tổng</div>
              <div className="text-lg font-semibold text-accent">
                {Math.round(todoList.completionPercentage)}%
              </div>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-6 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Day Selector */}
          <div className="lg:col-span-1">
            <Card>
              <h3 className="font-semibold text-primary-text mb-4 flex items-center gap-2">
                <Calendar size={18} />
                Chọn ngày
              </h3>
              <div className="grid grid-cols-7 lg:grid-cols-5 gap-2">
                {getDayOptions().map((day) => (
                  <button
                    key={day}
                    onClick={() => setSelectedDay(day)}
                    className={`p-2 rounded-lg text-sm font-medium transition-colors ${
                      selectedDay === day
                        ? 'bg-accent text-white'
                        : 'bg-gray-800 text-secondary-text hover:bg-gray-700'
                    }`}
                  >
                    {day}
                  </button>
                ))}
              </div>
            </Card>

            {/* Timer Section */}
            {activeTask && (
              <div className="mt-6">
                <Card>
                  <h3 className="font-semibold text-primary-text mb-4">Timer</h3>
                  <div className="mb-4">
                    <h4 className="text-sm font-medium text-primary-text mb-1">
                      {activeTask.title}
                    </h4>
                    <p className="text-xs text-secondary-text">
                      {activeTask.description}
                    </p>
                  </div>
                  <Timer
                    durationInSeconds={(activeTask.estimatedDuration || 30) * 60}
                    onComplete={handleTimerComplete}
                  />
                  <div className="mt-4">
                    <Button
                      variant="primary"
                      onClick={() => handleTaskComplete(activeTask)}
                      className="w-full"
                    >
                      Đánh dấu hoàn thành
                    </Button>
                  </div>
                </Card>
              </div>
            )}
          </div>

          {/* Tasks for Selected Day */}
          <div className="lg:col-span-2">
            <div className="mb-6">
              <h2 className="text-xl font-semibold text-primary-text mb-2">
                Ngày {selectedDay}
              </h2>
              <p className="text-secondary-text">
                {todosForDay.length} task cho ngày này
              </p>
            </div>

            <div className="space-y-4">
              {todosForDay.length === 0 ? (
                <Card>
                  <div className="text-center py-8">
                    <Calendar className="mx-auto text-secondary-text mb-4" size={48} />
                    <p className="text-secondary-text">Không có task nào cho ngày này</p>
                  </div>
                </Card>
              ) : (
                todosForDay.map((todo) => {
                  const StatusIcon = getStatusIcon(todo.status);
                  const isActive = activeTask?.id === todo.id;
                  
                  return (
                    <Card
                      key={todo.id}
                      className={`${isActive ? 'ring-2 ring-accent' : ''}`}
                    >
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <div className="flex items-center gap-3 mb-2">
                            <StatusIcon 
                              size={18} 
                              className={getStatusColor(todo.status)}
                            />
                            <h3 className="font-medium text-primary-text">
                              {todo.title}
                            </h3>
                            <span className="text-xs text-secondary-text bg-gray-800 px-2 py-1 rounded">
                              {todo.estimatedDuration}p
                            </span>
                          </div>
                          <p className="text-secondary-text text-sm mb-3">
                            {todo.description}
                          </p>
                        </div>
                      </div>

                      <div className="flex items-center justify-between">
                        <div className="text-xs text-secondary-text">
                          Task {todo.orderInDay} of day {todo.dayNumber}
                        </div>
                        <div className="flex gap-2">
                          {todo.status === TodoStatus.PENDING && (
                            <Button
                              variant="primary"
                              icon={Play}
                              onClick={() => handleTaskStart(todo)}
                              size="sm"
                            >
                              Bắt đầu
                            </Button>
                          )}
                          {todo.status === TodoStatus.IN_PROGRESS && !isActive && (
                            <Button
                              variant="secondary"
                              onClick={() => setActiveTask(todo)}
                              size="sm"
                            >
                              Tiếp tục
                            </Button>
                          )}
                          {todo.status !== TodoStatus.COMPLETED && (
                            <Button
                              variant="secondary"
                              icon={Check}
                              onClick={() => handleTaskComplete(todo)}
                              size="sm"
                            >
                              Hoàn thành
                            </Button>
                          )}
                        </div>
                      </div>
                    </Card>
                  );
                })
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};