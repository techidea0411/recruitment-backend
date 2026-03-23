-- ================================================================
-- V3: Comprehensive Seed Data
-- All passwords = Admin@123  (bcrypt hash below)
-- ================================================================

DO $$
DECLARE
  -- Recruiters
  r1 UUID; r2 UUID; r3 UUID;
  -- Candidates
  c1 UUID; c2 UUID; c3 UUID; c4 UUID; c5 UUID;
  c6 UUID; c7 UUID; c8 UUID; c9 UUID; c10 UUID;
  -- Candidate profiles
  cp1 UUID; cp2 UUID; cp3 UUID; cp4 UUID; cp5 UUID;
  cp6 UUID; cp7 UUID; cp8 UUID; cp9 UUID; cp10 UUID;
  -- Recruiter profiles
  rp1 UUID; rp2 UUID; rp3 UUID;
  -- Jobs
  j1  UUID; j2  UUID; j3  UUID; j4  UUID; j5  UUID;
  j6  UUID; j7  UUID; j8  UUID; j9  UUID; j10 UUID;
  j11 UUID; j12 UUID;
  -- Applications
  a1  UUID; a2  UUID; a3  UUID; a4  UUID; a5  UUID;
  a6  UUID; a7  UUID; a8  UUID; a9  UUID; a10 UUID;
  a11 UUID; a12 UUID; a13 UUID; a14 UUID; a15 UUID;
  a16 UUID; a17 UUID; a18 UUID; a19 UUID; a20 UUID;

  role_recruiter  INT;
  role_candidate  INT;
  pwd             TEXT := '$2a$10$rDkPvvAFV8kqwvKJzwlRv.FDXwN1BN4RCNBDrGNbUGJCGHzINniWe';

BEGIN

  SELECT id INTO role_recruiter FROM roles WHERE name = 'ROLE_RECRUITER';
  SELECT id INTO role_candidate FROM roles WHERE name = 'ROLE_CANDIDATE';

  -- ── RECRUITERS ─────────────────────────────────────────────────

  INSERT INTO users (id, first_name, last_name, email, password, phone, active, email_verified)
  VALUES
    (gen_random_uuid(), 'Sarah',   'Mitchell', 'sarah.mitchell@company.com',  pwd, '+1-555-0101', true, true),
    (gen_random_uuid(), 'David',   'Chen',     'david.chen@company.com',      pwd, '+1-555-0102', true, true),
    (gen_random_uuid(), 'Priya',   'Sharma',   'priya.sharma@company.com',    pwd, '+1-555-0103', true, true);

  SELECT id INTO r1 FROM users WHERE email = 'sarah.mitchell@company.com';
  SELECT id INTO r2 FROM users WHERE email = 'david.chen@company.com';
  SELECT id INTO r3 FROM users WHERE email = 'priya.sharma@company.com';

  INSERT INTO user_roles (user_id, role_id) VALUES (r1, role_recruiter),(r2, role_recruiter),(r3, role_recruiter);

  INSERT INTO recruiter_profiles (id, user_id, department, designation, bio)
  VALUES
    (gen_random_uuid(), r1, 'Engineering',   'Senior Talent Acquisition Lead',
      'Passionate about connecting top engineering talent with innovative companies. 8+ years in tech recruiting.'),
    (gen_random_uuid(), r2, 'Product',       'Talent Acquisition Manager',
      'Specialist in product and design hiring. Previously a product manager myself, I understand what great product talent looks like.'),
    (gen_random_uuid(), r3, 'Data & Analytics', 'Technical Recruiter',
      'Focused on data science and analytics roles. Strong network in the data community.');

  SELECT id INTO rp1 FROM recruiter_profiles WHERE user_id = r1;
  SELECT id INTO rp2 FROM recruiter_profiles WHERE user_id = r2;
  SELECT id INTO rp3 FROM recruiter_profiles WHERE user_id = r3;

  -- ── CANDIDATES ─────────────────────────────────────────────────

  INSERT INTO users (id, first_name, last_name, email, password, phone, active, email_verified) VALUES
    (gen_random_uuid(), 'Alex',     'Johnson',  'alex.johnson@email.com',     pwd, '+1-555-1001', true, true),
    (gen_random_uuid(), 'Maria',    'Garcia',   'maria.garcia@email.com',     pwd, '+1-555-1002', true, true),
    (gen_random_uuid(), 'James',    'Wilson',   'james.wilson@email.com',     pwd, '+1-555-1003', true, true),
    (gen_random_uuid(), 'Aisha',    'Patel',    'aisha.patel@email.com',      pwd, '+1-555-1004', true, true),
    (gen_random_uuid(), 'Liam',     'O''Brien', 'liam.obrien@email.com',      pwd, '+1-555-1005', true, true),
    (gen_random_uuid(), 'Yuna',     'Kim',      'yuna.kim@email.com',         pwd, '+1-555-1006', true, true),
    (gen_random_uuid(), 'Marcus',   'Thompson', 'marcus.thompson@email.com',  pwd, '+1-555-1007', true, true),
    (gen_random_uuid(), 'Sofia',    'Rossi',    'sofia.rossi@email.com',      pwd, '+1-555-1008', true, true),
    (gen_random_uuid(), 'Noah',     'Anderson', 'noah.anderson@email.com',    pwd, '+1-555-1009', true, true),
    (gen_random_uuid(), 'Fatima',   'Al-Hassan','fatima.alhassan@email.com',  pwd, '+1-555-1010', true, true);

  SELECT id INTO c1  FROM users WHERE email = 'alex.johnson@email.com';
  SELECT id INTO c2  FROM users WHERE email = 'maria.garcia@email.com';
  SELECT id INTO c3  FROM users WHERE email = 'james.wilson@email.com';
  SELECT id INTO c4  FROM users WHERE email = 'aisha.patel@email.com';
  SELECT id INTO c5  FROM users WHERE email = 'liam.obrien@email.com';
  SELECT id INTO c6  FROM users WHERE email = 'yuna.kim@email.com';
  SELECT id INTO c7  FROM users WHERE email = 'marcus.thompson@email.com';
  SELECT id INTO c8  FROM users WHERE email = 'sofia.rossi@email.com';
  SELECT id INTO c9  FROM users WHERE email = 'noah.anderson@email.com';
  SELECT id INTO c10 FROM users WHERE email = 'fatima.alhassan@email.com';

  INSERT INTO user_roles (user_id, role_id) VALUES
    (c1,role_candidate),(c2,role_candidate),(c3,role_candidate),(c4,role_candidate),(c5,role_candidate),
    (c6,role_candidate),(c7,role_candidate),(c8,role_candidate),(c9,role_candidate),(c10,role_candidate);

  -- ── CANDIDATE PROFILES ─────────────────────────────────────────

  INSERT INTO candidate_profiles
    (id, user_id, headline, summary, skills, experience_years, current_company, current_title,
     linkedin_url, github_url, city, state, country)
  VALUES
    (gen_random_uuid(), c1,
     'Senior Full-Stack Engineer | React & Java',
     'Experienced software engineer with 6 years building scalable web applications. Passionate about clean code and developer experience.',
     'Java,Spring Boot,React,TypeScript,PostgreSQL,Docker,Kubernetes,AWS',
     6, 'TechCorp Inc.', 'Senior Software Engineer',
     'https://linkedin.com/in/alexjohnson', 'https://github.com/alexjohnson',
     'San Francisco', 'CA', 'USA'),

    (gen_random_uuid(), c2,
     'Product Designer | UX/UI Specialist',
     'Creative product designer with a strong focus on user-centered design. 4 years of experience designing intuitive digital products.',
     'Figma,Adobe XD,Sketch,User Research,Prototyping,Design Systems,CSS',
     4, 'DesignHub', 'Product Designer',
     'https://linkedin.com/in/mariagarcia', NULL,
     'New York', 'NY', 'USA'),

    (gen_random_uuid(), c3,
     'Data Scientist | ML Engineer',
     'Data scientist specializing in machine learning and statistical modeling. Strong background in Python and big data technologies.',
     'Python,TensorFlow,PyTorch,SQL,Spark,Kafka,Scikit-learn,R,Tableau',
     5, 'DataInsights Co.', 'Data Scientist',
     'https://linkedin.com/in/jameswilson', 'https://github.com/jameswilson',
     'Seattle', 'WA', 'USA'),

    (gen_random_uuid(), c4,
     'DevOps Engineer | Cloud Infrastructure',
     'Infrastructure and DevOps engineer with expertise in cloud platforms and CI/CD automation. AWS certified.',
     'AWS,GCP,Terraform,Ansible,Docker,Kubernetes,Jenkins,Python,Bash',
     7, 'CloudSystems Ltd.', 'Lead DevOps Engineer',
     'https://linkedin.com/in/aishapatel', 'https://github.com/aishapatel',
     'Austin', 'TX', 'USA'),

    (gen_random_uuid(), c5,
     'Frontend Developer | Angular & Vue Specialist',
     'Frontend developer passionate about building beautiful, responsive web applications. Strong CSS and JavaScript skills.',
     'Angular,Vue.js,TypeScript,CSS,HTML,Jest,Cypress,Storybook',
     3, 'WebCraft Agency', 'Frontend Developer',
     'https://linkedin.com/in/liamobrien', 'https://github.com/liamobrien',
     'Dublin', NULL, 'Ireland'),

    (gen_random_uuid(), c6,
     'Mobile Developer | iOS & Android',
     'Cross-platform mobile developer with 5 years experience. Published 10+ apps on the App Store and Google Play.',
     'Swift,Kotlin,React Native,Flutter,Firebase,REST APIs,GraphQL',
     5, 'AppWorks Studio', 'Mobile Developer',
     'https://linkedin.com/in/yunakim', 'https://github.com/yunakim',
     'Seoul', NULL, 'South Korea'),

    (gen_random_uuid(), c7,
     'Backend Engineer | Microservices & APIs',
     'Backend engineer specializing in distributed systems and high-performance APIs. Fan of functional programming.',
     'Go,Python,Node.js,PostgreSQL,Redis,RabbitMQ,gRPC,Docker',
     4, 'FinTech Solutions', 'Backend Engineer',
     'https://linkedin.com/in/marcusthompson', 'https://github.com/marcusthompson',
     'London', NULL, 'UK'),

    (gen_random_uuid(), c8,
     'QA Engineer | Test Automation Expert',
     'Quality assurance engineer with expertise in automated testing frameworks. Passionate about software quality and reliability.',
     'Selenium,Cypress,JUnit,TestNG,Python,Java,Postman,JMeter',
     4, 'QualitySoft', 'Senior QA Engineer',
     'https://linkedin.com/in/sofiarossi', NULL,
     'Milan', NULL, 'Italy'),

    (gen_random_uuid(), c9,
     'Security Engineer | Penetration Testing',
     'Cybersecurity professional with expertise in application security and penetration testing. CEH certified.',
     'Penetration Testing,OWASP,Python,Burp Suite,Nmap,AWS Security,SIEM',
     6, 'CyberShield Inc.', 'Security Engineer',
     'https://linkedin.com/in/noahanderson', 'https://github.com/noahanderson',
     'Chicago', 'IL', 'USA'),

    (gen_random_uuid(), c10,
     'AI/ML Engineer | NLP Specialist',
     'Machine learning engineer focusing on NLP and large language models. Experience deploying ML models at scale.',
     'Python,PyTorch,HuggingFace,LangChain,FastAPI,Docker,MLflow,OpenAI API',
     4, 'AIVentures', 'ML Engineer',
     'https://linkedin.com/in/fatimaalhassan', 'https://github.com/fatimaalhassan',
     'Dubai', NULL, 'UAE');

  SELECT id INTO cp1  FROM candidate_profiles WHERE user_id = c1;
  SELECT id INTO cp2  FROM candidate_profiles WHERE user_id = c2;
  SELECT id INTO cp3  FROM candidate_profiles WHERE user_id = c3;
  SELECT id INTO cp4  FROM candidate_profiles WHERE user_id = c4;
  SELECT id INTO cp5  FROM candidate_profiles WHERE user_id = c5;
  SELECT id INTO cp6  FROM candidate_profiles WHERE user_id = c6;
  SELECT id INTO cp7  FROM candidate_profiles WHERE user_id = c7;
  SELECT id INTO cp8  FROM candidate_profiles WHERE user_id = c8;
  SELECT id INTO cp9  FROM candidate_profiles WHERE user_id = c9;
  SELECT id INTO cp10 FROM candidate_profiles WHERE user_id = c10;

  -- ── EDUCATION ──────────────────────────────────────────────────

  INSERT INTO educations (id, candidate_profile_id, institution, degree, field_of_study, start_date, end_date, grade) VALUES
    (gen_random_uuid(), cp1, 'MIT',                          'Bachelor of Science', 'Computer Science',    '2014-09-01', '2018-06-01', '3.9 GPA'),
    (gen_random_uuid(), cp1, 'Stanford University',          'Master of Science',   'Software Engineering','2018-09-01', '2020-06-01', '4.0 GPA'),
    (gen_random_uuid(), cp2, 'Parsons School of Design',     'Bachelor of Fine Arts','Interaction Design',  '2015-09-01', '2019-06-01', 'Honours'),
    (gen_random_uuid(), cp3, 'Carnegie Mellon University',   'Bachelor of Science', 'Statistics',          '2014-09-01', '2018-06-01', '3.8 GPA'),
    (gen_random_uuid(), cp3, 'University of Washington',     'Master of Science',   'Data Science',        '2018-09-01', '2020-06-01', '3.9 GPA'),
    (gen_random_uuid(), cp4, 'Georgia Tech',                 'Bachelor of Science', 'Computer Engineering','2012-09-01', '2016-06-01', '3.7 GPA'),
    (gen_random_uuid(), cp5, 'Trinity College Dublin',       'Bachelor of Science', 'Computer Science',    '2017-09-01', '2021-06-01', 'First Class'),
    (gen_random_uuid(), cp6, 'Korea University',             'Bachelor of Science', 'Software Engineering','2015-03-01', '2019-02-01', '4.1 / 4.5'),
    (gen_random_uuid(), cp7, 'University of Cambridge',      'Master of Engineering','Computer Science',    '2016-10-01', '2020-06-01', 'Distinction'),
    (gen_random_uuid(), cp8, 'Politecnico di Milano',        'Bachelor of Science', 'Information Systems', '2016-09-01', '2020-07-01', '110/110'),
    (gen_random_uuid(), cp9, 'University of Illinois',       'Bachelor of Science', 'Cybersecurity',       '2013-09-01', '2017-06-01', '3.8 GPA'),
    (gen_random_uuid(), cp10,'American University in Dubai', 'Bachelor of Science', 'Artificial Intelligence','2016-09-01','2020-06-01','4.0 GPA');

  -- ── EXPERIENCE ─────────────────────────────────────────────────

  INSERT INTO experiences (id, candidate_profile_id, company, title, location, start_date, end_date, current, description) VALUES
    (gen_random_uuid(), cp1, 'TechCorp Inc.',   'Senior Software Engineer',      'San Francisco, CA', '2020-07-01', NULL,         true,
     'Lead engineer on core platform team. Architected migration from monolith to microservices serving 2M+ daily users. Reduced API latency by 40%.'),
    (gen_random_uuid(), cp1, 'StartupXYZ',      'Software Engineer',             'San Francisco, CA', '2018-06-01', '2020-06-01', false,
     'Full-stack development using React and Node.js. Built real-time collaboration features used by 50K+ users.'),

    (gen_random_uuid(), cp2, 'DesignHub',       'Product Designer',              'New York, NY',      '2021-01-01', NULL,         true,
     'Lead designer for B2B SaaS product. Redesigned onboarding flow that increased activation by 35%. Manage design system with 200+ components.'),
    (gen_random_uuid(), cp2, 'Creative Agency', 'UX Designer',                  'New York, NY',      '2019-06-01', '2020-12-01', false,
     'Designed digital experiences for Fortune 500 clients including banking, retail and healthcare sectors.'),

    (gen_random_uuid(), cp3, 'DataInsights Co.','Data Scientist',               'Seattle, WA',       '2021-03-01', NULL,         true,
     'Build and deploy ML models for customer churn prediction (89% accuracy) and demand forecasting. Manage Spark pipelines processing 10TB/day.'),
    (gen_random_uuid(), cp3, 'Analytics Corp',  'Junior Data Scientist',        'Seattle, WA',       '2018-07-01', '2021-02-01', false,
     'Developed statistical models and dashboards for retail clients. Automated 30 manual reporting processes.'),

    (gen_random_uuid(), cp4, 'CloudSystems Ltd.','Lead DevOps Engineer',        'Austin, TX',        '2019-05-01', NULL,         true,
     'Manage cloud infrastructure across AWS and GCP for 50+ microservices. Built CI/CD pipelines reducing deployment time from 2 hours to 8 minutes.'),
    (gen_random_uuid(), cp4, 'Infrastructure Co','DevOps Engineer',             'Dallas, TX',        '2016-06-01', '2019-04-01', false,
     'Migrated on-premise infrastructure to AWS. Implemented Kubernetes cluster for 20 production services.'),

    (gen_random_uuid(), cp5, 'WebCraft Agency', 'Frontend Developer',           'Dublin, Ireland',   '2022-01-01', NULL,         true,
     'Build Angular applications for enterprise clients. Created reusable component library used across 8 client projects.'),

    (gen_random_uuid(), cp6, 'AppWorks Studio', 'Mobile Developer',             'Seoul, South Korea','2020-03-01', NULL,         true,
     'Lead mobile developer for 3 flagship apps with 500K+ combined downloads. Reduced app load time by 60% through performance optimization.'),

    (gen_random_uuid(), cp7, 'FinTech Solutions','Backend Engineer',            'London, UK',        '2021-06-01', NULL,         true,
     'Build high-throughput payment processing APIs handling £50M+ daily transactions. Designed event-driven architecture using Kafka.'),

    (gen_random_uuid(), cp8, 'QualitySoft',     'Senior QA Engineer',          'Milan, Italy',      '2021-09-01', NULL,         true,
     'Build and maintain Selenium/Cypress test automation suites with 2000+ tests. Reduced regression testing time from 3 days to 4 hours.'),

    (gen_random_uuid(), cp9, 'CyberShield Inc.','Security Engineer',           'Chicago, IL',       '2019-08-01', NULL,         true,
     'Conduct penetration tests and security audits for enterprise clients. Identified critical vulnerabilities preventing potential data breaches.'),

    (gen_random_uuid(), cp10,'AIVentures',      'ML Engineer',                  'Dubai, UAE',        '2022-01-01', NULL,         true,
     'Build production NLP pipelines processing 1M+ documents daily. Fine-tuned LLMs for domain-specific tasks achieving state-of-the-art benchmarks.');

  -- ── JOBS ───────────────────────────────────────────────────────

  INSERT INTO jobs (id, title, department, location, employment_type, salary_min, salary_max,
                    description, required_skills, experience_level, status, deadline, recruiter_id)
  VALUES
    (gen_random_uuid(),'Senior Software Engineer','Engineering','San Francisco, CA (Hybrid)','FULL_TIME',
     140000,180000,
     'We are looking for a Senior Software Engineer to join our core platform team. You will architect and build scalable systems that power our product used by millions of users. You will mentor junior engineers and collaborate closely with product and design teams.\n\nResponsibilities:\n- Design and implement backend services using Java/Spring Boot\n- Lead technical discussions and code reviews\n- Collaborate with product managers to define technical requirements\n- Mentor junior and mid-level engineers\n\nBenefits:\n- Competitive salary and equity\n- Full health, dental and vision coverage\n- Flexible working hours\n- Annual learning budget of $3,000',
     'Java,Spring Boot,Microservices,PostgreSQL,Docker,Kubernetes,AWS',
     'SENIOR','PUBLISHED','2025-06-30',r1),

    (gen_random_uuid(),'Product Designer','Product','New York, NY (Remote)','FULL_TIME',
     110000,145000,
     'Join our product design team to create exceptional user experiences for our B2B SaaS platform. You will own the end-to-end design process from user research to final delivery.\n\nResponsibilities:\n- Conduct user research and usability testing\n- Design wireframes, prototypes and high-fidelity mockups\n- Maintain and evolve our design system\n- Collaborate with engineering to ensure accurate implementation',
     'Figma,User Research,Prototyping,Design Systems,UX Writing',
     'MID','PUBLISHED','2025-05-31',r2),

    (gen_random_uuid(),'Staff Data Scientist','Data & Analytics','Seattle, WA (Hybrid)','FULL_TIME',
     160000,200000,
     'Lead data science initiatives across the company as our Staff Data Scientist. You will define our ML strategy, build foundational models and mentor the data science team.\n\nResponsibilities:\n- Define and execute our machine learning roadmap\n- Build production ML models for core product features\n- Collaborate with engineering on ML infrastructure\n- Mentor data scientists and analysts',
     'Python,TensorFlow,PyTorch,SQL,Spark,Statistics,MLOps',
     'SENIOR','PUBLISHED','2025-07-15',r3),

    (gen_random_uuid(),'DevOps Engineer','Infrastructure','Austin, TX (Remote)','FULL_TIME',
     120000,155000,
     'We are growing our infrastructure team and looking for an experienced DevOps Engineer to help us scale our cloud infrastructure and improve developer productivity.\n\nResponsibilities:\n- Manage and optimise our AWS/GCP infrastructure\n- Build and maintain CI/CD pipelines\n- Implement infrastructure as code using Terraform\n- Monitor system performance and reliability',
     'AWS,GCP,Terraform,Docker,Kubernetes,CI/CD,Python',
     'MID','PUBLISHED','2025-06-15',r1),

    (gen_random_uuid(),'Frontend Engineer - Angular','Engineering','London, UK (Hybrid)','FULL_TIME',
     80000,110000,
     'Looking for a talented Frontend Engineer to build our next-generation web application. You will work closely with our design and backend teams to deliver exceptional user experiences.',
     'Angular,TypeScript,HTML,CSS,RxJS,NgRx,Jest',
     'MID','PUBLISHED','2025-05-30',r2),

    (gen_random_uuid(),'Mobile Developer - React Native','Engineering','Remote','FULL_TIME',
     100000,135000,
     'Join our mobile team to build and maintain our iOS and Android applications using React Native. You will own the mobile roadmap and work directly with product and design.',
     'React Native,TypeScript,iOS,Android,Firebase,REST APIs',
     'MID','PUBLISHED','2025-06-30',r3),

    (gen_random_uuid(),'Backend Engineer - Go','Engineering','Berlin, Germany (Hybrid)','FULL_TIME',
     90000,125000,
     'We are building our next-generation API platform and looking for a Go engineer to help architect and build high-performance microservices.',
     'Go,gRPC,PostgreSQL,Redis,Docker,Kubernetes,Kafka',
     'MID','PUBLISHED','2025-07-31',r1),

    (gen_random_uuid(),'QA Automation Engineer','Engineering','Remote','FULL_TIME',
     80000,105000,
     'Help us maintain and improve software quality across our product suite. You will design and implement automated testing strategies and advocate for engineering best practices.',
     'Selenium,Cypress,Python,Java,API Testing,Performance Testing,CI/CD',
     'MID','PUBLISHED','2025-06-30',r2),

    (gen_random_uuid(),'Security Engineer','Security','Chicago, IL (Hybrid)','FULL_TIME',
     130000,165000,
     'Join our security team to protect our platform and customers. You will conduct security assessments, implement security controls and respond to security incidents.',
     'Penetration Testing,OWASP,Python,AWS Security,SIEM,SOC2,ISO27001',
     'SENIOR','PUBLISHED','2025-07-30',r3),

    (gen_random_uuid(),'AI/ML Engineer - NLP','AI Research','Dubai, UAE (Hybrid)','FULL_TIME',
     120000,160000,
     'Join our AI research team to build the next generation of NLP-powered features. You will work on cutting-edge language models and deploy them at scale.',
     'Python,PyTorch,HuggingFace,LangChain,FastAPI,MLflow,NLP',
     'SENIOR','PUBLISHED','2025-08-31',r1),

    (gen_random_uuid(),'Engineering Manager','Engineering','San Francisco, CA','FULL_TIME',
     180000,230000,
     'We are looking for an Engineering Manager to lead our platform engineering team of 8 engineers. You will be responsible for technical direction, team growth and delivery execution.',
     'Team Leadership,System Design,Java,AWS,Agile,Roadmap Planning',
     'LEAD','PUBLISHED','2025-06-30',r2),

    (gen_random_uuid(),'Data Analyst','Data & Analytics','New York, NY (Hybrid)','FULL_TIME',
     75000,100000,
     'Join our data team as a Data Analyst. You will build dashboards, analyse user behaviour and provide actionable insights to our product and business teams.',
     'SQL,Python,Tableau,Power BI,Excel,Statistics,Google Analytics',
     'ENTRY','PUBLISHED','2025-05-31',r3);

  SELECT id INTO j1  FROM jobs WHERE title = 'Senior Software Engineer';
  SELECT id INTO j2  FROM jobs WHERE title = 'Product Designer';
  SELECT id INTO j3  FROM jobs WHERE title = 'Staff Data Scientist';
  SELECT id INTO j4  FROM jobs WHERE title = 'DevOps Engineer';
  SELECT id INTO j5  FROM jobs WHERE title = 'Frontend Engineer - Angular';
  SELECT id INTO j6  FROM jobs WHERE title = 'Mobile Developer - React Native';
  SELECT id INTO j7  FROM jobs WHERE title = 'Backend Engineer - Go';
  SELECT id INTO j8  FROM jobs WHERE title = 'QA Automation Engineer';
  SELECT id INTO j9  FROM jobs WHERE title = 'Security Engineer';
  SELECT id INTO j10 FROM jobs WHERE title = 'AI/ML Engineer - NLP';
  SELECT id INTO j11 FROM jobs WHERE title = 'Engineering Manager';
  SELECT id INTO j12 FROM jobs WHERE title = 'Data Analyst';

  -- ── APPLICATIONS ───────────────────────────────────────────────

  INSERT INTO applications (id, job_id, candidate_id, cover_letter, stage, rating, recruiter_notes, created_at, updated_at)
  VALUES
    -- Senior Software Engineer (j1)
    (gen_random_uuid(), j1, c1,
     'I am excited to apply for the Senior Software Engineer role. With 6 years of experience building scalable Java/Spring Boot systems, I believe I am an excellent fit for this position.',
     'INTERVIEW', 4, 'Strong technical background. Passed coding assessment with 95%. Culture fit looks great. Schedule panel interview.',
     NOW() - INTERVAL '14 days', NOW() - INTERVAL '3 days'),

    (gen_random_uuid(), j1, c4,
     'As a DevOps engineer with cloud infrastructure experience, I am looking to transition into a full-stack role. My experience with distributed systems would add unique perspective.',
     'SCREENING', 3, 'Interesting profile. Has DevOps background but wants to move to full-stack. Worth a screening call.',
     NOW() - INTERVAL '10 days', NOW() - INTERVAL '5 days'),

    (gen_random_uuid(), j1, c7,
     'Backend engineer with strong distributed systems experience applying for the Senior SWE role. I have led several high-impact projects in Go and am eager to expand into Java.',
     'APPLIED', NULL, NULL,
     NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),

    -- Product Designer (j2)
    (gen_random_uuid(), j2, c2,
     'Product design is my passion. I have 4 years of experience designing user-centered experiences and would love to bring my skills to your team.',
     'OFFER', 5, 'Outstanding portfolio. Exceptional UX skills. References checked — all glowing. Extending offer at $130K.',
     NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days'),

    (gen_random_uuid(), j2, c5,
     'While my primary expertise is frontend development, I have a strong design eye and have worked closely with design teams on multiple projects.',
     'REJECTED', 2, 'Technically good developer but does not have core product design skills. Not a fit for this role.',
     NOW() - INTERVAL '15 days', NOW() - INTERVAL '8 days'),

    -- Data Scientist (j3)
    (gen_random_uuid(), j3, c3,
     'With 5 years of data science experience and expertise in TensorFlow and PyTorch, I am very excited about the Staff Data Scientist role at your company.',
     'INTERVIEW', 5, 'Top candidate. PhD level knowledge. Panel interview scheduled. Strong recommendation from technical screen.',
     NOW() - INTERVAL '18 days', NOW() - INTERVAL '4 days'),

    (gen_random_uuid(), j3, c10,
     'As an ML engineer specializing in NLP, I bring a unique perspective to the Staff Data Scientist role with my experience deploying models at scale.',
     'SCREENING', 4, 'Strong ML background. NLP specialization is relevant. Schedule technical phone screen.',
     NOW() - INTERVAL '12 days', NOW() - INTERVAL '6 days'),

    -- DevOps (j4)
    (gen_random_uuid(), j4, c4,
     'DevOps and cloud infrastructure is my specialty. I have 7 years of experience with AWS, GCP, Terraform and Kubernetes.',
     'HIRED', 5, 'Perfect fit. All rounds passed with flying colours. Offer accepted. Start date: next month.',
     NOW() - INTERVAL '30 days', NOW() - INTERVAL '5 days'),

    -- Frontend (j5)
    (gen_random_uuid(), j5, c5,
     'Angular is my primary framework and I am excited to contribute to your frontend team.',
     'INTERVIEW', 4, 'Good Angular skills demonstrated in technical test. Setting up final interview.',
     NOW() - INTERVAL '12 days', NOW() - INTERVAL '3 days'),

    (gen_random_uuid(), j5, c1,
     'Applying for the Frontend Engineer role. Although my primary expertise is full-stack, I have strong Angular and TypeScript skills.',
     'APPLIED', NULL, NULL,
     NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),

    -- Mobile (j6)
    (gen_random_uuid(), j6, c6,
     'Mobile development is my passion. I have published 10+ apps and have 5 years of cross-platform mobile experience.',
     'OFFER', 5, 'Brilliant mobile developer. Strong portfolio. Extending offer pending background check.',
     NOW() - INTERVAL '22 days', NOW() - INTERVAL '3 days'),

    -- Backend Go (j7)
    (gen_random_uuid(), j7, c7,
     'Go is my primary language. I have 4 years building high-performance microservices and APIs in production.',
     'SCREENING', 4, 'Impressive Go background. Schedule technical interview.',
     NOW() - INTERVAL '8 days', NOW() - INTERVAL '4 days'),

    -- QA (j8)
    (gen_random_uuid(), j8, c8,
     'QA automation is my specialty with expertise in Selenium, Cypress and building comprehensive test frameworks.',
     'HIRED', 5, 'Excellent QA engineer. Strong automation skills. Offer accepted.',
     NOW() - INTERVAL '35 days', NOW() - INTERVAL '7 days'),

    -- Security (j9)
    (gen_random_uuid(), j9, c9,
     'I have 6 years of security engineering experience including penetration testing and cloud security.',
     'INTERVIEW', 4, 'Strong security background. Technical assessment passed. Panel interview arranged.',
     NOW() - INTERVAL '16 days', NOW() - INTERVAL '5 days'),

    -- AI/ML (j10)
    (gen_random_uuid(), j10, c10,
     'NLP and large language models are my area of expertise. I have deployed several LLM-based systems in production.',
     'INTERVIEW', 5, 'Outstanding ML/NLP skills. Top candidate for the role.',
     NOW() - INTERVAL '11 days', NOW() - INTERVAL '2 days'),

    -- Engineering Manager (j11)
    (gen_random_uuid(), j11, c1,
     'After 6 years as an individual contributor and tech lead, I am ready to move into engineering management.',
     'SCREENING', 3, 'Technical skills strong but limited management experience. Explore further.',
     NOW() - INTERVAL '7 days', NOW() - INTERVAL '3 days'),

    -- Data Analyst (j12)
    (gen_random_uuid(), j12, c3,
     'While I am a data scientist, I am very interested in the analyst role as it aligns with our team needs.',
     'APPLIED', NULL, NULL,
     NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),

    (gen_random_uuid(), j12, c2,
     'I have strong analytical skills and experience with Tableau and Google Analytics from my design research work.',
     'SCREENING', 3, 'Interesting background mixing design and analytics.',
     NOW() - INTERVAL '9 days', NOW() - INTERVAL '5 days'),

    -- Additional applications for richer pipeline
    (gen_random_uuid(), j1, c6,
     'Applying for the Senior SWE role with strong backend development experience.',
     'APPLIED', NULL, NULL,
     NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),

    (gen_random_uuid(), j3, c9,
     'Security data science is an emerging field and my background uniquely positions me for this role.',
     'REJECTED', 2, 'Skills do not match requirements closely enough.',
     NOW() - INTERVAL '20 days', NOW() - INTERVAL '12 days');

  -- Get application IDs for interviews
  SELECT id INTO a1  FROM applications WHERE job_id = j1 AND candidate_id = c1;
  SELECT id INTO a2  FROM applications WHERE job_id = j2 AND candidate_id = c2;
  SELECT id INTO a3  FROM applications WHERE job_id = j3 AND candidate_id = c3;
  SELECT id INTO a4  FROM applications WHERE job_id = j5 AND candidate_id = c5;
  SELECT id INTO a5  FROM applications WHERE job_id = j6 AND candidate_id = c6;
  SELECT id INTO a6  FROM applications WHERE job_id = j9 AND candidate_id = c9;
  SELECT id INTO a7  FROM applications WHERE job_id = j10 AND candidate_id = c10;
  SELECT id INTO a8  FROM applications WHERE job_id = j3 AND candidate_id = c10;

  -- ── INTERVIEWS ─────────────────────────────────────────────────

  INSERT INTO interviews
    (id, application_id, scheduled_at, duration, interview_type, meeting_link,
     interviewer_name, interviewer_email, feedback, interview_rating, status)
  VALUES
    -- Alex Johnson - Senior SWE (a1) - completed technical + upcoming panel
    (gen_random_uuid(), a1, NOW() - INTERVAL '10 days', 60, 'VIDEO',
     'https://meet.google.com/abc-defg-hij',
     'Sarah Mitchell', 'sarah.mitchell@company.com',
     'Excellent problem solving. Solved all 3 coding challenges optimally. Strong system design knowledge. Highly recommend moving forward.',
     5, 'COMPLETED'),

    (gen_random_uuid(), a1, NOW() + INTERVAL '3 days', 90, 'VIDEO',
     'https://meet.google.com/xyz-uvwx-ijk',
     'Sarah Mitchell', 'sarah.mitchell@company.com',
     NULL, NULL, 'SCHEDULED'),

    -- Maria Garcia - Product Designer (a2) - completed all rounds
    (gen_random_uuid(), a2, NOW() - INTERVAL '15 days', 60, 'VIDEO',
     'https://zoom.us/j/123456789',
     'David Chen', 'david.chen@company.com',
     'Exceptional design thinking. Portfolio review was outstanding. Creative problem solving and clear communication of design decisions.',
     5, 'COMPLETED'),

    (gen_random_uuid(), a2, NOW() - INTERVAL '8 days', 60, 'VIDEO',
     'https://zoom.us/j/987654321',
     'David Chen', 'david.chen@company.com',
     'Culture fit interview — excellent. Collaborative, humble and thoughtful. Perfect candidate.',
     5, 'COMPLETED'),

    -- James Wilson - Staff Data Scientist (a3)
    (gen_random_uuid(), a3, NOW() - INTERVAL '8 days', 75, 'VIDEO',
     'https://teams.microsoft.com/meet/abc123',
     'Priya Sharma', 'priya.sharma@company.com',
     'Deep ML knowledge. Explained complex concepts clearly. Strong leadership experience. Move to panel.',
     5, 'COMPLETED'),

    (gen_random_uuid(), a3, NOW() + INTERVAL '5 days', 120, 'VIDEO',
     'https://teams.microsoft.com/meet/xyz789',
     'Priya Sharma', 'priya.sharma@company.com',
     NULL, NULL, 'SCHEDULED'),

    -- Liam O'Brien - Frontend (a4)
    (gen_random_uuid(), a4, NOW() + INTERVAL '2 days', 60, 'VIDEO',
     'https://meet.google.com/frontend-456',
     'David Chen', 'david.chen@company.com',
     NULL, NULL, 'SCHEDULED'),

    -- Yuna Kim - Mobile Developer (a5) - completed, offer extended
    (gen_random_uuid(), a5, NOW() - INTERVAL '18 days', 60, 'PHONE',
     NULL,
     'Priya Sharma', 'priya.sharma@company.com',
     'Great communication skills. Solid mobile development fundamentals.',
     4, 'COMPLETED'),

    (gen_random_uuid(), a5, NOW() - INTERVAL '12 days', 90, 'VIDEO',
     'https://meet.google.com/mobile-789',
     'Priya Sharma', 'priya.sharma@company.com',
     'Impressive app portfolio and deep platform knowledge. Strong recommendation.',
     5, 'COMPLETED'),

    -- Noah Anderson - Security Engineer (a6)
    (gen_random_uuid(), a6, NOW() + INTERVAL '4 days', 90, 'VIDEO',
     'https://meet.google.com/security-101',
     'Sarah Mitchell', 'sarah.mitchell@company.com',
     NULL, NULL, 'SCHEDULED'),

    -- Fatima Al-Hassan - AI/ML (a7)
    (gen_random_uuid(), a7, NOW() + INTERVAL '1 day', 90, 'VIDEO',
     'https://meet.google.com/aiml-202',
     'Sarah Mitchell', 'sarah.mitchell@company.com',
     NULL, NULL, 'SCHEDULED'),

    -- Fatima Al-Hassan - Data Scientist screening (a8)
    (gen_random_uuid(), a8, NOW() - INTERVAL '5 days', 45, 'PHONE',
     NULL,
     'Priya Sharma', 'priya.sharma@company.com',
     'Solid ML background. NLP specialization is a plus. Recommend technical round.',
     4, 'COMPLETED');

  -- ── NOTIFICATIONS ──────────────────────────────────────────────

  INSERT INTO notifications (id, recipient_id, title, message, type, read_status, link) VALUES
    -- Recruiter notifications (r1 = Sarah)
    (gen_random_uuid(), r1,
     'New Application Received',
     'Alex Johnson applied for Senior Software Engineer position.',
     'APPLICATION', false, '/applications'),
    (gen_random_uuid(), r1,
     'Interview Completed',
     'Technical interview with Alex Johnson for Senior Software Engineer has been completed. Rating: 5/5.',
     'INTERVIEW', true, '/interviews'),
    (gen_random_uuid(), r1,
     'New Application Received',
     'Marcus Thompson applied for Backend Engineer - Go position.',
     'APPLICATION', false, '/applications'),
    (gen_random_uuid(), r1,
     'Upcoming Interview Tomorrow',
     'Panel interview with Alex Johnson for Senior Software Engineer is scheduled for tomorrow at 2:00 PM.',
     'INTERVIEW', false, '/interviews'),

    -- Recruiter notifications (r2 = David)
    (gen_random_uuid(), r2,
     'Offer Extended',
     'Offer for Maria Garcia (Product Designer) has been sent. Awaiting response.',
     'APPLICATION', false, '/applications'),
    (gen_random_uuid(), r2,
     'Application Update',
     'Liam O''Brien interview scheduled for Frontend Engineer - Angular role.',
     'INTERVIEW', false, '/interviews'),
    (gen_random_uuid(), r2,
     'New Application',
     'Alex Johnson also applied for the Frontend Engineer role.',
     'APPLICATION', true, '/applications'),

    -- Recruiter notifications (r3 = Priya)
    (gen_random_uuid(), r3,
     'Candidate Hired',
     'Yuna Kim has accepted the offer for Mobile Developer - React Native. Start date confirmed.',
     'APPLICATION', true, '/applications'),
    (gen_random_uuid(), r3,
     'Interview Feedback',
     'Fatima Al-Hassan screening call completed. Positive feedback. Schedule technical round.',
     'INTERVIEW', false, '/interviews'),

    -- Candidate notifications (c1 = Alex)
    (gen_random_uuid(), c1,
     'Application Received',
     'Your application for Senior Software Engineer at our company has been received. We will review it shortly.',
     'APPLICATION', true, '/my-applications'),
    (gen_random_uuid(), c1,
     'Interview Scheduled',
     'Congratulations! You have been shortlisted for Senior Software Engineer. A technical interview has been scheduled.',
     'INTERVIEW', true, '/my-applications'),
    (gen_random_uuid(), c1,
     'Panel Interview Tomorrow',
     'Reminder: Your panel interview for Senior Software Engineer is tomorrow. Good luck!',
     'INTERVIEW', false, '/my-applications'),

    -- Candidate notifications (c2 = Maria)
    (gen_random_uuid(), c2,
     'Offer Extended!',
     'Congratulations! You have been extended an offer for the Product Designer position. Please check your email for details.',
     'APPLICATION', false, '/my-applications'),
    (gen_random_uuid(), c2,
     'Application Status Update',
     'Great news! Your application for Product Designer has progressed to the offer stage.',
     'APPLICATION', true, '/my-applications'),

    -- Candidate notifications (c3 = James)
    (gen_random_uuid(), c3,
     'Interview Scheduled',
     'You have been shortlisted for Staff Data Scientist. A technical interview has been scheduled for next week.',
     'INTERVIEW', true, '/my-applications'),
    (gen_random_uuid(), c3,
     'Panel Interview Scheduled',
     'You have progressed to the panel interview stage for Staff Data Scientist. Details sent to your email.',
     'INTERVIEW', false, '/my-applications'),

    -- Candidate notifications (c4 = Aisha - hired)
    (gen_random_uuid(), c4,
     'You''re Hired!',
     'Congratulations! You have been selected for the DevOps Engineer position. Welcome to the team!',
     'APPLICATION', true, '/my-applications'),

    -- Candidate notifications (c5 = Liam)
    (gen_random_uuid(), c5,
     'Interview Scheduled',
     'Congratulations on being shortlisted for Frontend Engineer - Angular! An interview has been scheduled.',
     'INTERVIEW', false, '/my-applications'),

    -- Candidate notifications (c6 = Yuna - hired)
    (gen_random_uuid(), c6,
     'Offer Accepted - Welcome!',
     'Your offer for Mobile Developer - React Native has been confirmed. Looking forward to having you on the team!',
     'APPLICATION', true, '/my-applications'),

    -- Candidate notifications (c8 - hired)
    (gen_random_uuid(), c8,
     'You''re Hired!',
     'Congratulations! You have been selected for the QA Automation Engineer position.',
     'APPLICATION', true, '/my-applications');

END $$;
