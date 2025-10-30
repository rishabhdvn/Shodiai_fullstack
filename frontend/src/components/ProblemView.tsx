import React from 'react';
import { Problem, TestCase } from '@/utils/api';

interface ProblemViewProps {
  problem: Problem;
}

const ProblemView: React.FC<ProblemViewProps> = ({ problem }) => {
  return (
    <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
      <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600">
        <h2 className="text-xl font-semibold">{problem.title}</h2>
        <div className="flex space-x-4 mt-2 text-sm">
          <div className="flex items-center">
            <span className="font-medium text-primary-600">Points:</span>
            <span className="ml-1">{problem.points}</span>
          </div>
          <div className="flex items-center">
            <span className="font-medium text-primary-600">Time Limit:</span>
            <span className="ml-1">{problem.timeLimit} ms</span>
          </div>
          <div className="flex items-center">
            <span className="font-medium text-primary-600">Memory Limit:</span>
            <span className="ml-1">{problem.memoryLimit} MB</span>
          </div>
        </div>
      </div>
      <div className="p-4">
        <div className="prose dark:prose-invert max-w-none">
          <div dangerouslySetInnerHTML={{ __html: problem.description.replace(/\n/g, '<br/>') }} />
        </div>
        
        {problem.publicTestCases && problem.publicTestCases.length > 0 && (
          <div className="mt-6">
            <h3 className="text-lg font-medium mb-2">Example Test Cases</h3>
            <div className="space-y-4">
              {problem.publicTestCases.map((testCase: TestCase) => (
                <div key={testCase.id} className="border border-gray-200 dark:border-gray-700 rounded-md overflow-hidden">
                  <div className="flex">
                    <div className="w-1/2 p-3 bg-gray-50 dark:bg-gray-700">
                      <h4 className="text-sm font-medium mb-1">Input:</h4>
                      <pre className="bg-gray-100 dark:bg-gray-800 p-2 rounded text-sm overflow-x-auto">
                        {testCase.input}
                      </pre>
                    </div>
                    <div className="w-1/2 p-3 bg-gray-50 dark:bg-gray-700 border-l border-gray-200 dark:border-gray-700">
                      <h4 className="text-sm font-medium mb-1">Expected Output:</h4>
                      <pre className="bg-gray-100 dark:bg-gray-800 p-2 rounded text-sm overflow-x-auto">
                        {testCase.expectedOutput}
                      </pre>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default ProblemView;
