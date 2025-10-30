import React, { useState } from 'react';
import Editor from '@monaco-editor/react';
import { SubmissionRequest, Submission } from '@/utils/api';
import api from '@/utils/api';
import toast from 'react-hot-toast';

interface CodeEditorProps {
  problemId: number;
  userId: number;
  onSubmissionChange: (submission: Submission | null) => void;
}

const CodeEditor: React.FC<CodeEditorProps> = ({ problemId, userId, onSubmissionChange }) => {
  const [code, setCode] = useState<string>('// Write your code here');
  const [language, setLanguage] = useState<string>('java');
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [currentSubmissionId, setCurrentSubmissionId] = useState<number | null>(null);
  
  const languageOptions = [
    { value: 'java', label: 'Java', template: 'public class Solution {\n    public static void main(String[] args) {\n        // Write your code here\n    }\n}' },
    { value: 'python', label: 'Python', template: '# Write your code here\n' },
    { value: 'javascript', label: 'JavaScript', template: '// Write your code here\n' },
    { value: 'c++', label: 'C++', template: '#include <iostream>\n\nint main() {\n    // Write your code here\n    return 0;\n}' }
  ];
  
  const handleLanguageChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const lang = e.target.value;
    setLanguage(lang);
    
    // Apply template for the selected language
    const selectedLang = languageOptions.find(opt => opt.value === lang);
    if (selectedLang) {
      setCode(selectedLang.template);
    }
  };
  
  const handleSubmit = async () => {
    try {
      setIsSubmitting(true);
      onSubmissionChange(null); // Reset previous submission
      
      const submissionRequest: SubmissionRequest = {
        userId,
        problemId,
        code,
        language
      };
      
      const submission = await api.submitSolution(submissionRequest);
      setCurrentSubmissionId(submission.id);
      onSubmissionChange(submission);
      
      // Start polling for status
      startPolling(submission.id);
      
      toast.success('Submission received! Checking your solution...');
    } catch (error) {
      console.error('Submission error:', error);
      toast.error('Error submitting your code. Please try again.');
    } finally {
      setIsSubmitting(false);
    }
  };
  
  const startPolling = (submissionId: number) => {
    const interval = setInterval(async () => {
      try {
        const status = await api.getSubmissionStatus(submissionId);
        onSubmissionChange(status);
        
        // Stop polling when the submission is judged
        if (status.status !== 'PENDING' && status.status !== 'RUNNING') {
          clearInterval(interval);
        }
      } catch (error) {
        console.error('Error polling submission status:', error);
        clearInterval(interval);
      }
    }, 2000);
  };
  
  return (
    <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
      <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600 flex justify-between items-center">
        <h2 className="text-xl font-semibold">Code Editor</h2>
        <div className="flex space-x-2 items-center">
          <select 
            value={language}
            onChange={handleLanguageChange}
            className="bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-600 rounded px-2 py-1"
          >
            {languageOptions.map(option => (
              <option key={option.value} value={option.value}>{option.label}</option>
            ))}
          </select>
          <button 
            onClick={handleSubmit}
            disabled={isSubmitting}
            className={`btn btn-primary ${isSubmitting ? 'opacity-50 cursor-not-allowed' : ''}`}
          >
            {isSubmitting ? 'Submitting...' : 'Submit'}
          </button>
        </div>
      </div>
      <div className="h-[500px] border-b border-gray-200 dark:border-gray-700">
        <Editor
          height="100%"
          defaultLanguage={language}
          language={language}
          value={code}
          onChange={(value) => setCode(value || '')}
          theme="vs-dark"
          options={{
            minimap: { enabled: false },
            fontSize: 14,
            wordWrap: 'on',
            automaticLayout: true,
          }}
        />
      </div>
    </div>
  );
};

export default CodeEditor;
