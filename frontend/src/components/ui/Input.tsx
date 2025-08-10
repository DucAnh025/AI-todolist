import React from 'react';

interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  variant?: 'default' | 'main-prompt';
}

export const Input: React.FC<InputProps> = ({
  label,
  error,
  variant = 'default',
  className = '',
  ...props
}) => {
  const baseClasses = 'w-full text-primary-text focus:outline-none transition-colors';
  
  const variantClasses = {
    default: 'bg-gray-900 border border-neutral-700 text-base rounded-lg py-2 px-4 focus:ring-2 focus:ring-blue-600 focus:border-transparent',
    'main-prompt': 'bg-gray-900 border border-neutral-700 text-base rounded-full py-3 px-6 focus:ring-2 focus:ring-blue-600'
  };

  return (
    <div className="w-full">
      {label && (
        <label className="block text-sm font-medium text-primary-text mb-2">
          {label}
        </label>
      )}
      <input
        className={`${baseClasses} ${variantClasses[variant]} ${error ? 'border-red-500' : ''} ${className}`}
        {...props}
      />
      {error && (
        <p className="mt-1 text-sm text-red-500">{error}</p>
      )}
    </div>
  );
};