import React from 'react';
import { Submission } from '@/utils/api';

interface SubmissionStatusProps {
  submission: Submission | null;
}

const SubmissionStatus: React.FC<SubmissionStatusProps> = ({ submission }) => {
  if (!submission) {
    return null;
  }
  
  const getStatusColor = (status: string): string => {
    switch (status) {
      case 'ACCEPTED':
        return 'bg-green-100 text-green-800 border-green-200';
      case 'PENDING':
      case 'RUNNING':
        return 'bg-yellow-100 text-yellow-800 border-yellow-200';
      case 'WRONG_ANSWER':
      case 'TIME_LIMIT_EXCEEDED':
      case 'MEMORY_LIMIT_EXCEEDED':
      case 'RUNTIME_ERROR':
      case 'COMPILATION_ERROR':
        return 'bg-red-100 text-red-800 border-red-200';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-200';
    }
  };
  
  const formatStatus = (status: string): string => {
    return status.replace(/_/g, ' ');
  };
  
  return (
    <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden mt-4">
      <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600">
        <h2 className="text-xl font-semibold">Submission Results</h2>
      </div>
      <div className="p-4">
        <div className="flex flex-wrap gap-4">
          <div className="flex-1 min-w-[200px]">
            <div className="mb-2 text-sm font-medium text-gray-600 dark:text-gray-400">Status</div>
            <div className={`inline-block px-3 py-1 rounded-full border ${getStatusColor(submission.status)}`}>
              {formatStatus(submission.status)}
            </div>
          </div>
          
          {submission.executionTime !== null && (
            <div>
              <div className="mb-2 text-sm font-medium text-gray-600 dark:text-gray-400">Time</div>
              <div>{submission.executionTime} ms</div>
            </div>
          )}
          
          {submission.memoryUsed !== null && (
            <div>
              <div className="mb-2 text-sm font-medium text-gray-600 dark:text-gray-400">Memory</div>
              <div>{submission.memoryUsed} KB</div>
            </div>
          )}
          
          <div>
            <div className="mb-2 text-sm font-medium text-gray-600 dark:text-gray-400">Submitted</div>
            <div>{new Date(submission.submittedAt).toLocaleString()}</div>
          </div>
        </div>
        
        {submission.output && (
          <div className="mt-4">
            <div className="mb-2 text-sm font-medium text-gray-600 dark:text-gray-400">Output</div>
            <pre className="bg-gray-100 dark:bg-gray-700 p-3 rounded-md overflow-x-auto text-sm">
              {submission.output}
            </pre>
          </div>
        )}
      </div>
    </div>
  );
};

export default SubmissionStatus;
