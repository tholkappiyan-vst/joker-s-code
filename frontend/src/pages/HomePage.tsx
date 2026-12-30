import React from 'react';
import { Link } from 'react-router-dom';

const HomePage: React.FC = () => {
  return (
    <div className="min-h-screen bg-white">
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
              <Link
                to="/register"
                className="px-8 py-3 bg-white text-primary-900 rounded-lg font-semibold hover:bg-primary-50 transition-colors text-lg"
              >
                Get Started Free
              </Link>
              <Link
                to="/login"
                className="px-8 py-3 border-2 border-white text-white rounded-lg font-semibold hover:bg-white/10 transition-colors text-lg"
              >
                Sign In
              </Link>
            </div>
          </div>
        </div>

        {/* Stats Bar */}
        <div className="relative px-4 pb-12">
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
              description="Curated problems across all difficulty levels. Practice with real-time code execution and instant feedback."
              features={['Multiple languages supported', 'Instant feedback', 'Tag-based filtering', 'Difficulty progression']}
            />
            <FeatureCard
              icon={<TrophyIcon />}
              title="Competitive Contests"
              description="Regular ICPC-style contests with live leaderboards. Compete globally and track your progress."
              features={['Live rankings', 'Real-time scoreboard', 'Rating system', 'Contest history']}
            />
            <FeatureCard
              icon={<BookOpenIcon />}
              title="Structured Learning Tracks"
              description="Guided paths from beginner to expert. Follow curated problem sequences with progress tracking."
              features={['Progress tracking', 'Curated sequences', 'Difficulty progression', 'Completion certificates']}
            />
          </div>
        </div>
      </section>

      {/* How it works */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">How It Works</h2>
            <p className="text-lg text-gray-600 max-w-2xl mx-auto">
              Get started in minutes and begin your coding journey.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <StepCard
              step="1"
              title="Create Your Account"
              description="Sign up for free and set up your profile. No credit card required."
            />
            <StepCard
              step="2"
              title="Choose Your Path"
              description="Browse problems by difficulty, enroll in learning tracks, or register for upcoming contests."
            />
            <StepCard
              step="3"
              title="Start Coding"
              description="Solve problems in our built-in code editor with instant feedback and detailed test results."
            />
          </div>
        </div>
      </section>

      {/* Roles Section */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">Built for Everyone</h2>
            <p className="text-lg text-gray-600 max-w-2xl mx-auto">
              Whether you're a learner, content creator, or platform administrator.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <RoleCard
              title="Candidates"
              color="bg-green-500"
              description="Solve problems, join contests, enroll in learning tracks, and track your progress."
            />
            <RoleCard
              title="Authors"
              color="bg-blue-500"
              description="Create and publish problems, build learning tracks, and organize contests."
            />
            <RoleCard
              title="Admins"
              color="bg-purple-500"
              description="Manage users, approve registrations, assign roles, and oversee platform operations."
            />
            <RoleCard
              title="Super Admins"
              color="bg-red-500"
              description="Full platform control including admin management, audit logs, and system configuration."
            />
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
          <div className="flex flex-wrap gap-4 justify-center">
            <Link
              to="/register"
              className="inline-flex items-center gap-2 px-8 py-3 bg-white text-primary-900 rounded-lg font-semibold text-lg hover:bg-primary-50 transition-colors"
            >
              Get Started Free
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7l5 5m0 0l-5 5m5-5H6" />
              </svg>
            </Link>
            <Link
              to="/login"
              className="inline-flex items-center gap-2 px-8 py-3 border-2 border-white text-white rounded-lg font-semibold text-lg hover:bg-white/10 transition-colors"
            >
              Sign In
            </Link>
          </div>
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

const StepCard: React.FC<{
  step: string;
  title: string;
  description: string;
}> = ({ step, title, description }) => (
  <div className="text-center">
    <div className="w-16 h-16 rounded-full bg-primary-600 text-white text-2xl font-bold flex items-center justify-center mx-auto mb-6">
      {step}
    </div>
    <h3 className="text-xl font-semibold text-gray-900 mb-3">{title}</h3>
    <p className="text-gray-600">{description}</p>
  </div>
);

const RoleCard: React.FC<{
  title: string;
  color: string;
  description: string;
}> = ({ title, color, description }) => (
  <div className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-lg transition-all duration-200">
    <div className={`w-12 h-12 rounded-lg ${color} flex items-center justify-center mb-4`}>
      <span className="text-white font-bold text-lg">{title[0]}</span>
    </div>
    <h3 className="text-lg font-semibold text-gray-900 mb-2">{title}</h3>
    <p className="text-sm text-gray-600">{description}</p>
  </div>
);

const CodeIcon: React.FC = () => (
  <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" />
  </svg>
);

const TrophyIcon: React.FC = () => (
  <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
  </svg>
);

const BookOpenIcon: React.FC = () => (
  <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
  </svg>
);

export default HomePage;
