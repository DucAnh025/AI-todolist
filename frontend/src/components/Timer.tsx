import React, { useState, useEffect, useRef } from 'react';
import { Play, Pause, Square } from 'lucide-react';
import { Button } from './ui/Button';

interface TimerProps {
  durationInSeconds: number;
  onComplete?: () => void;
  onStart?: () => void;
  onPause?: () => void;
  onReset?: () => void;
}

export const Timer: React.FC<TimerProps> = ({
  durationInSeconds,
  onComplete,
  onStart,
  onPause,
  onReset
}) => {
  const [timeLeft, setTimeLeft] = useState(durationInSeconds);
  const [isRunning, setIsRunning] = useState(false);
  const intervalRef = useRef<NodeJS.Timeout | null>(null);

  useEffect(() => {
    setTimeLeft(durationInSeconds);
  }, [durationInSeconds]);

  useEffect(() => {
    if (isRunning && timeLeft > 0) {
      intervalRef.current = setInterval(() => {
        setTimeLeft(prev => {
          if (prev <= 1) {
            setIsRunning(false);
            onComplete?.();
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    } else {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    }

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [isRunning, timeLeft, onComplete]);

  const formatTime = (seconds: number): string => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`;
  };

  const handleStart = () => {
    setIsRunning(true);
    onStart?.();
  };

  const handlePause = () => {
    setIsRunning(false);
    onPause?.();
  };

  const handleReset = () => {
    setIsRunning(false);
    setTimeLeft(durationInSeconds);
    onReset?.();
  };

  const progress = ((durationInSeconds - timeLeft) / durationInSeconds) * 100;

  return (
    <div className="bg-card-bg border border-border-color rounded-lg p-6 text-center">
      <div className="mb-4">
        <div className="text-4xl font-mono text-primary-text mb-2">
          {formatTime(timeLeft)}
        </div>
        <div className="w-full bg-gray-700 rounded-full h-2">
          <div 
            className="bg-accent h-2 rounded-full transition-all duration-1000 ease-linear"
            style={{ width: `${progress}%` }}
          />
        </div>
      </div>
      
      <div className="flex justify-center gap-3">
        {!isRunning ? (
          <Button
            variant="primary"
            icon={Play}
            onClick={handleStart}
            disabled={timeLeft === 0}
          >
            Start
          </Button>
        ) : (
          <Button
            variant="secondary"
            icon={Pause}
            onClick={handlePause}
          >
            Pause
          </Button>
        )}
        
        <Button
          variant="secondary"
          icon={Square}
          onClick={handleReset}
        >
          Reset
        </Button>
      </div>
    </div>
  );
};