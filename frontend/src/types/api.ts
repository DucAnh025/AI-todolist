// API Types
export interface User {
  id: number;
  username: string;
  email: string;
  createdAt: string;
  updatedAt: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  success: boolean;
  message: string;
  userId?: number;
  username?: string;
  email?: string;
}

export const Priority = {
  LOW: 'LOW',
  MEDIUM: 'MEDIUM', 
  HIGH: 'HIGH',
  URGENT: 'URGENT'
} as const;

export type Priority = typeof Priority[keyof typeof Priority];

export const TodoStatus = {
  PENDING: 'PENDING',
  IN_PROGRESS: 'IN_PROGRESS',
  COMPLETED: 'COMPLETED'
} as const;

export type TodoStatus = typeof TodoStatus[keyof typeof TodoStatus];

export interface Todo {
  id: number;
  title: string;
  description: string;
  priority: Priority;
  status: TodoStatus;
  createdAt: string;
  updatedAt: string;
  userId: number;
  todoListId?: number;
  dayNumber?: number;
  orderInDay?: number;
  estimatedDuration?: number;
}

export interface TodoList {
  id: number;
  title: string;
  goal: string;
  totalDays: number;
  taskDuration: number;
  totalTasks: number;
  completedTasks: number;
  completionPercentage: number;
  createdAt: string;
  updatedAt: string;
  userId: number;
  todos?: Todo[];
}

export interface CreateAiTodoListRequest {
  goal: string;
  totalDays: number;
  taskDuration: number;
}

export interface CreateTodoRequest {
  title: string;
  description?: string;
  priority: Priority;
}

export interface UpdateTodoRequest {
  title?: string;
  description?: string;
  priority?: Priority;
  status?: TodoStatus;
}