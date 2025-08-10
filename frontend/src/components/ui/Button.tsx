import React from 'react';
import type { LucideIcon } from 'lucide-react';

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'icon';
  size?: 'sm' | 'md' | 'lg';
  icon?: LucideIcon;
  loading?: boolean;
  children?: React.ReactNode;
}

export const Button: React.FC<ButtonProps> = ({
  variant = 'primary',
  size = 'md',
  icon: Icon,
  loading = false,
  children,
  className = '',
  disabled,
  ...props
}) => {
  const baseClasses = 'focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-opacity-75 transition-colors';
  
  const sizeClasses = {
    sm: 'py-1 px-2 text-sm',
    md: 'py-2 px-4',
    lg: 'py-3 px-6 text-lg'
  };
  
  const variantClasses = {
    primary: 'bg-accent text-white font-semibold rounded-lg hover:bg-accent-hover disabled:opacity-50',
    secondary: 'flex items-center gap-2 text-primary-text bg-transparent hover:bg-gray-800 rounded-lg',
    icon: 'text-secondary-text hover:text-primary-text hover:bg-gray-800 rounded-full'
  };

  const iconSizes = {
    sm: 14,
    md: 16,
    lg: 20
  };

  const isDisabled = disabled || loading;

  return (
    <button
      className={`${baseClasses} ${variantClasses[variant]} ${sizeClasses[size]} ${className}`}
      disabled={isDisabled}
      {...props}
    >
      {loading ? (
        <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
      ) : Icon ? (
        <Icon size={iconSizes[size]} />
      ) : null}
      {children && <span>{children}</span>}
    </button>
  );
};