import axios from 'axios';
import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  Todo,
  TodoList,
  CreateAiTodoListRequest,
  CreateTodoRequest,
  UpdateTodoRequest
} from '../types/api';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Auth API
export const authApi = {
  login: async (credentials: LoginRequest): Promise<AuthResponse> => {
    const response = await api.post('/auth/login', credentials);
    return response.data;
  },

  register: async (userData: RegisterRequest): Promise<AuthResponse> => {
    const response = await api.post('/auth/register', userData);
    return response.data;
  },

  checkUsername: async (username: string): Promise<{ exists: boolean; available: boolean }> => {
    const response = await api.get(`/auth/check-username/${username}`);
    return response.data;
  },

  checkEmail: async (email: string): Promise<{ exists: boolean; available: boolean }> => {
    const response = await api.get(`/auth/check-email/${email}`);
    return response.data;
  },
};

// Todo API
export const todoApi = {
  getAllTodos: async (userId: number): Promise<Todo[]> => {
    const response = await api.get(`/todos?userId=${userId}`);
    return response.data;
  },

  getTodoById: async (id: number, userId: number): Promise<Todo> => {
    const response = await api.get(`/todos/${id}?userId=${userId}`);
    return response.data;
  },

  createTodo: async (todo: CreateTodoRequest, userId: number): Promise<Todo> => {
    const response = await api.post(`/todos?userId=${userId}`, todo);
    return response.data;
  },

  updateTodo: async (id: number, updates: UpdateTodoRequest, userId: number): Promise<Todo> => {
    const response = await api.put(`/todos/${id}?userId=${userId}`, updates);
    return response.data;
  },

  deleteTodo: async (id: number, userId: number): Promise<void> => {
    await api.delete(`/todos/${id}?userId=${userId}`);
  },

  getTodosByStatus: async (status: string, userId: number): Promise<Todo[]> => {
    const response = await api.get(`/todos/status/${status}?userId=${userId}`);
    return response.data;
  },
};

// TodoList API
export const todoListApi = {
  getAllTodoLists: async (userId: number): Promise<TodoList[]> => {
    const response = await api.get(`/todo-lists?userId=${userId}`);
    return response.data;
  },

  getTodoListById: async (id: number, userId: number): Promise<TodoList> => {
    const response = await api.get(`/todo-lists/${id}?userId=${userId}`);
    return response.data;
  },

  createAiTodoList: async (request: CreateAiTodoListRequest, userId: number): Promise<TodoList> => {
    const response = await api.post(`/todo-lists/ai-generate?userId=${userId}`, request);
    return response.data;
  },

  deleteTodoList: async (id: number, userId: number): Promise<void> => {
    await api.delete(`/todo-lists/${id}?userId=${userId}`);
  },

  getTodosByDay: async (todoListId: number, dayNumber: number, userId: number): Promise<Todo[]> => {
    const response = await api.get(`/todo-lists/${todoListId}/days/${dayNumber}/todos?userId=${userId}`);
    return response.data;
  },
};