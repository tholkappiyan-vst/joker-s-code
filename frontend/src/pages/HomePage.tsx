import React from 'react';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';

const HomePage: React.FC = () => {
  const { isAuthenticated } = useAuthStore();

  const { data: featuredProblems } = useQuery({
    queryKey: ['featured-problems'],
    queryFn: () => apiHelpers.problems.list({ page: 0, size: 4 }),
  });

  const { data: upcomingContests } = useQuery({
    queryKey: ['upcoming-contests-home'],
    queryFn: () => apiHelpers.contests.list({ page: 0, size: 3, status: 'SCHEDULED' }),
  });

  const { data: popularTracks } = useQuery({
    queryKey: ['popular-tracks'],
    queryFn: () => apiHelpers.tracks.list({ page: 0, size: 3, status: 'PUBLISHED' }),
  });

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Hero Section */}
      <section className="relative bg-gradient-to-br from-primary-900 via-primary-800 to-indigo-900 text-white overflow-hidden">
        <div className="absolute inset-0 bg-[url('data:image/svg+xml,%3Csvg width=%2260%22 height=%2260%22 viewBox=%220 0 60 60%22 xmlns=%22http://www.w3.org/2000/svg%22%3E%3Cg fill=%22none%22 fill-rule=%22evenodd%22%3E%3Cg fill=%22%23ffffff%22 fill-opacity=%220.03%22%3E%3Cpath d=%22M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 36v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 6V0H4v4H0v2h4v4h2V6h4V4H6z%22/%3E%3C/g%3E%3C/g%3E%3C/svg%3E')] opacity-50" />
        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24 sm:py-32">
          <div className="max-w-3xl">
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold tracking-tight mb-6">
              Master Coding Skills
              <br />
              <span className="text-primary-300">Compete & Learn</span>
            </h1>
            <p className="text-xl text-primary-100 mb-8 max-w-2xl">
              Practice algorithmic problems, join competitive programming contests, and follow structured learning tracks. Built for developers who want to excel.
            </p>
            <div className="flex flex-wrap gap-4">
              {isAuthenticated ? (
                <>
                  <Link
                    to="/dashboard"
                    className="px-8 py-3 bg-white text-primary-900 rounded-lg font-semibold hover:bg-primary-50 transition-colors text-lg"
                  >
                    Go to Dashboard
                  </Link>
                  <Link
                    to="/problems"
                    className="px-8 py-3 border-2 border-white text-white rounded-lg font-semibold hover:bg-white/10 transition-colors text-lg"
                  >
                    Browse Problems
                  </Link>
                </>
              ) : (
                <>
                  <Link
                    to="/register"
                    className="px-8 py-3 bg-white text-primary-900 rounded-lg font-semibold hover:bg-primary-50 transition-colors text-lg"
                  >
                    Start Free
                  </Link>
                  <Link
                    to="/problems"
                    className="px-8 py-3 border-2 border-white text-white rounded-lg font-semibold hover:bg-white/10 transition-colors text-lg"
                  >
                    Explore Problems
                  </Link>
                </>
              )}
            </div>
          </div>
        </div>

        {/* Stats Bar */}
        <div className="absolute bottom-0 left-0 right-0 -translate-y-1/2 px-4">
          <div className="max-w-7xl mx-auto">
            <div className="bg-white/10 backdrop-blur-sm rounded-2xl p-6 border border-white/20">
              <div className="grid grid-cols-2 md:grid-cols-4 gap-8 text-center">
                <div>
                  <p className="text-3xl font-bold">10,000+</p>
                  <p className="text-primary-200 text-sm">Problems</p>
                </div>
                <div>
                  <p className="text-3xl font-bold">500+</p>
                  <p className="text-primary-200 text-sm">Contests</p>
                </div>
                <div>
                  <p className="text-3xl font-bold">50+</p>
                  <p className="text-primary-200 text-sm">Learning Tracks</p>
                </div>
                <div>
                  <p className="text-3xl font-bold">100K+</p>
                  <p className="text-primary-200 text-sm">Active Coders</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">Everything You Need to Grow</h2>
            <p className="text-lg text-gray-600 max-w-2xl mx-auto">
              A comprehensive platform combining competitive programming, structured learning, and community features.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <FeatureCard
              icon={<CodeIcon />}
              title="Algorithmic Problems"
              description="10,000+ curated problems across all difficulty levels. Practice with real-time code execution, detailed explanations, and community discussions."
              features={['Multiple languages supported', 'Instant feedback', 'Detailed editorial', 'Tag-based filtering']}
            />
            <FeatureCard
              icon={<TrophyIcon />}
              title="Competitive Contests"
              description="Regular ICPC-style contests with live leaderboards. Compete globally, earn ratings, and track your progress on the world stage."
              features={['Live rankings', 'Real-time scoreboard', 'Rating system', 'Contest history']}
            />
            <FeatureCard
              icon={<BookOpenIcon />}
              title="Structured Learning Tracks"
              description="Guided paths from beginner to expert. Follow curated problem sequences with progress tracking and milestone rewards."
              features={['Progress tracking', 'Estimated time', 'Prerequisites', 'Certificates']}
            />
          </div>
        </div>
      </section>

      {/* Recent Problems */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-2xl font-bold text-gray-900">Featured Problems</h2>
              <p className="text-gray-600">Hand-picked challenges to sharpen your skills</p>
            </div>
            <Link to="/problems" className="text-primary-600 hover:text-primary-700 font-medium">
              View All →
            </Link>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {featuredProblems?.data?.content?.map((problem: any) => (
              <Link key={problem.problemId} to={`/problems/${problem.slug}`} className="block">
                <div className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-lg hover:border-primary-300 transition-all duration-200">
                  <div className="flex items-center justify-between mb-3">
                    <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                      problem.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                      problem.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                      'bg-red-100 text-red-700'
                    }`}>
                      {problem.difficulty}
                    </span>
                    <span className="text-sm text-gray-500">{problem.acceptanceRate?.toFixed(1) || 0}% AC</span>
                  </div>
                  <h3 className="font-semibold text-gray-900 mb-2">{problem.title}</h3>
                  <p className="text-sm text-gray-500 line-clamp-2 mb-4">{problem.description?.substring(0, 100)}...</p>
                  <div className="flex flex-wrap gap-1">
                    {problem.tags?.slice(0, 3).map((tag: any) => (
                      <span key={tag.tagId} className="px-2 py-0.5 bg-gray-100 text-gray-600 rounded text-xs">
                        {tag.name}
                      </span>
                    ))}
                  </div>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Upcoming Contests */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-2xl font-bold text-gray-900">Upcoming Contests</h2>
              <p className="text-gray-600">Test your skills against the best</p>
            </div>
            <Link to="/contests" className="text-primary-600 hover:text-primary-700 font-medium">
              View All →
            </Link>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {upcomingContests?.data?.content?.length === 0 ? (
              <div className="col-span-full text-center py-12 text-gray-500">
                No upcoming contests at the moment. Check back later!
              </div>
            ) : (
              upcomingContests?.data?.content?.map((contest: any) => (
                <Link key={contest.contestId} to={`/contests/${contest.contestId}`} className="block">
                  <div className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-lg hover:border-primary-300 transition-all duration-200 h-full">
                    <div className="flex items-start justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-900">{contest.title}</h3>
                      <span className="px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-700">
                        {contest.status}
                      </span>
                    </div>
                    <p className="text-sm text-gray-500 mb-4 line-clamp-2">{contest.description}</p>
                    <div className="space-y-2 text-sm text-gray-600">
                      <div className="flex items-center gap-2">
                        <svg className="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        <span>Starts {new Date(contest.startTime).toLocaleString()}</span>
                      </div>
                      <div className="flex items-center gap-2">
                        <svg className="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        <span>{contest.durationMinutes} min • {contest.problemCount} problems</span>
                      </div>
                    </div>
                    <button className="mt-4 w-full px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors">
                      Register
                    </button>
                  </div>
                </Link>
              ))
            )}
          </div>
        </div>
      </section>

      {/* Learning Tracks */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-2xl font-bold text-gray-900">Popular Learning Tracks</h2>
              <p className="text-gray-600">Structured paths to mastery</p>
            </div>
            <Link to="/tracks" className="text-primary-600 hover:text-primary-700 font-medium">
              View All →
            </Link>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {popularTracks?.data?.content?.map((track: any) => (
              <Link key={track.trackId} to={`/tracks/${track.trackId}`} className="block">
                <div className="bg-white rounded-xl border border-gray-200 overflow-hidden hover:shadow-lg hover:border-primary-300 transition-all duration-200">
                  {track.thumbnailUrl ? (
                    <img src={track.thumbnailUrl} alt={track.title} className="w-full h-48 object-cover" />
                  ) : (
                    <div className="w-full h-48 bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center">
                      <BookOpenIcon className="w-16 h-16 text-white/50" />
                    </div>
                  )}
                  <div className="p-6">
                    <div className="flex items-center gap-2 mb-2">
                      <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                        track.difficulty === 'BEGINNER' ? 'bg-green-100 text-green-700' :
                        track.difficulty === 'INTERMEDIATE' ? 'bg-yellow-100 text-yellow-700' :
                        'bg-red-100 text-red-700'
                      }`}>
                        {track.difficulty}
                      </span>
                    </div>
                    <h3 className="font-semibold text-gray-900 mb-2">{track.title}</h3>
                    <p className="text-sm text-gray-500 mb-4 line-clamp-2">{track.description}</p>
                    <div className="flex items-center justify-between text-sm text-gray-500">
                      <span>{track.problemCount} problems • ~{track.estimatedHours}h</span>
                      <span>{track.enrollmentCount} enrolled</span>
                    </div>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-20 bg-primary-900 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-3xl sm:text-4xl font-bold mb-4">Ready to Level Up Your Coding Skills?</h2>
          <p className="text-xl text-primary-200 mb-8 max-w-2xl mx-auto">
            Join thousands of developers improving their algorithmic thinking every day. Free to start, no credit card required.
          </p>
          <Link
            to={isAuthenticated ? "/dashboard" : "/register"}
            className="inline-flex items-center gap-2 px-8 py-3 bg-white text-primary-900 rounded-lg font-semibold text-lg hover:bg-primary-50 transition-colors"
          >
            {isAuthenticated ? 'Continue Learning' : 'Get Started Free'}
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7l5 5m0 0l-5 5m5-5H6" />
            </svg>
          </Link>
        </div>
      </section>
    </div>
  );
};

const FeatureCard: React.FC<{
  icon: React.ReactNode;
  title: string;
  description: string;
  features: string[];
}> = ({ icon, title, description, features }) => (
  <div className="bg-white rounded-2xl border border-gray-200 p-8 hover:shadow-xl hover:border-primary-300 transition-all duration-300 h-full">
    <div className="w-14 h-14 rounded-xl bg-primary-100 text-primary-600 flex items-center justify-center mb-6">
      {icon}
    </div>
    <h3 className="text-xl font-semibold text-gray-900 mb-3">{title}</h3>
    <p className="text-gray-600 mb-6">{description}</p>
    <ul className="space-y-2">
      {features.map((feature, i) => (
        <li key={i} className="flex items-center gap-2 text-sm text-gray-600">
          <svg className="w-5 h-5 text-primary-600 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
            <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
          </svg>
          {feature}
        </li>
      ))}
    </ul>
  </div>
);

const CodeIcon: React.FC = () => (
  <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 20l4-16m4 16l4-16M6 12a4 4 0 11-8 0 4 4 0 018 0z" />
  </svg>
);

const TrophyIcon: React.FC = () => (
  <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
  </svg>
);

const BookOpenIcon: React.FC<{ className?: string }> = ({ className }) => (
  <svg className={`w-7 h-7 ${className || ''}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
  </svg>
);

export default HomePage;