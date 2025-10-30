import React, { useState, useEffect } from 'react';
import { useRouter } from 'next/router';
import Head from 'next/head';
import Header from '@/components/Header';
import ProblemView from '@/components/ProblemView';
import CodeEditor from '@/components/CodeEditor';
import SubmissionStatus from '@/components/SubmissionStatus';
import Leaderboard from '@/components/Leaderboard';
import api from '@/utils/api';
import { Contest, Problem, Submission } from '@/utils/api';
import toast from 'react-hot-toast';

export default function ContestPage() {
  const router = useRouter();
  const { contestId, username } = router.query;
  
  const [contest, setContest] = useState<Contest | null>(null);
  const [selectedProblem, setSelectedProblem] = useState<Problem | null>(null);
  const [submission, setSubmission] = useState<Submission | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [userId, setUserId] = useState<number>(1); // In a real app, this would come from authentication
  
  useEffect(() => {
    if (!contestId || !username) {
      toast.error('Missing contest ID or username');
      router.push('/');
      return;
    }
    
    const fetchContest = async () => {
      try {
        setIsLoading(true);
        
        // Fetch contest details
        const contestData = await api.getContest(Number(contestId));
        setContest(contestData);
        
        // If there are problems, select the first one by default
        if (contestData.problems && contestData.problems.length > 0) {
          // Simulate loading problem details - in a real app you'd fetch this from the API
          const problemDetail = {
            id: contestData.problems[0].id,
            title: contestData.problems[0].title,
            description: "Loading problem details...",
            points: contestData.problems[0].points,
            timeLimit: 2000,
            memoryLimit: 256,
            publicTestCases: []
          };
          setSelectedProblem(problemDetail);
        }
      } catch (error) {
        console.error('Error fetching contest:', error);
        toast.error('Failed to load contest');
      } finally {
        setIsLoading(false);
      }
    };
    
    fetchContest();
  }, [contestId, username, router]);
  
  const handleProblemSelect = (problemId: number) => {
    if (!contest) return;
    
    const selectedProblemSummary = contest.problems.find(p => p.id === problemId);
    if (!selectedProblemSummary) return;
    
    // In a real app, you would fetch the full problem details here
    // For now, we'll create a mock problem
    const problemDetail = {
      id: selectedProblemSummary.id,
      title: selectedProblemSummary.title,
      description: `This is the description for problem ${selectedProblemSummary.title}.\n\nWrite a program that solves this problem efficiently.`,
      points: selectedProblemSummary.points,
      timeLimit: 2000,
      memoryLimit: 256,
      publicTestCases: [
        {
          id: 1,
          input: "5",
          expectedOutput: "15"
        },
        {
          id: 2,
          input: "10",
          expectedOutput: "55"
        }
      ]
    };
    
    setSelectedProblem(problemDetail);
    setSubmission(null); // Reset submission when switching problems
  };
  
  if (isLoading) {
    return (
      <>
        <Head>
          <title>Loading Contest | Shodh AI</title>
        </Head>
        <Header title="Loading..." />
        <main className="container mx-auto px-4 py-8">
          <div className="animate-pulse space-y-4">
            <div className="h-8 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
            <div className="h-64 bg-gray-200 dark:bg-gray-700 rounded"></div>
          </div>
        </main>
      </>
    );
  }
  
  if (!contest) {
    return (
      <>
        <Head>
          <title>Contest Not Found | Shodh AI</title>
        </Head>
        <Header title="Error" />
        <main className="container mx-auto px-4 py-8">
          <div className="text-center">
            <h1 className="text-2xl font-bold mb-4">Contest Not Found</h1>
            <p className="mb-6">The contest you are looking for does not exist or has ended.</p>
            <button 
              onClick={() => router.push('/')}
              className="btn btn-primary"
            >
              Back to Home
            </button>
          </div>
        </main>
      </>
    );
  }
  
  return (
    <>
      <Head>
        <title>{contest.title} | Shodh AI Coding Contest</title>
      </Head>
      
      <Header title={contest.title} username={username as string} />
      
      <main className="container mx-auto px-4 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
          {/* Problem List Sidebar */}
          <div className="lg:col-span-1">
            <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
              <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600">
                <h2 className="text-xl font-semibold">Problems</h2>
              </div>
              <div className="divide-y divide-gray-200 dark:divide-gray-700">
                {contest.problems.map(problem => (
                  <button
                    key={problem.id}
                    onClick={() => handleProblemSelect(problem.id)}
                    className={`w-full text-left px-4 py-3 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors
                      ${selectedProblem?.id === problem.id ? 'bg-primary-50 dark:bg-primary-900' : ''}`}
                  >
                    <div className="font-medium">{problem.title}</div>
                    <div className="text-sm text-gray-500 dark:text-gray-400 mt-1">
                      {problem.points} points
                    </div>
                  </button>
                ))}
              </div>
            </div>
            
            {/* Leaderboard */}
            <div className="mt-6">
              <Leaderboard contestId={Number(contestId)} />
            </div>
          </div>
          
          {/* Main Content Area */}
          <div className="lg:col-span-3 space-y-6">
            {selectedProblem && (
              <>
                <ProblemView problem={selectedProblem} />
                <CodeEditor 
                  problemId={selectedProblem.id} 
                  userId={userId} 
                  onSubmissionChange={setSubmission} 
                />
                <SubmissionStatus submission={submission} />
              </>
            )}
          </div>
        </div>
      </main>
    </>
  );
}
