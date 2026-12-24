import React from "react";

const Home = React.lazy(() => import("../views/Home/Home"));
const DashboardIndicators = React.lazy(() =>
  import("../views/Dashboard/Dashboardcomp")
);
const Dashboard = React.lazy(() =>
  import("../views/Dashboard/Dashboardoverview")
);
const UserUsage = React.lazy(() => import("../views/UserUsage"));
const UserReward = React.lazy(() =>
  import("../views/UserReward/UserReward.js")
);
const PollAnalytics = React.lazy(() =>
  import("../views/PollAnalytics/PollAnalytics.js")
);
// const Reportingdashboard = React.lazy(() => import('../views/Indicators/Reportingdashboard'));
// const OtherIndicatorContainer = React.lazy(() => import('../views/Indicators/OtherIndicatorContainer'));
const Inbox = React.lazy(() => import("../views/Inbox/Inbox"));
const SmartSetUp = React.lazy(() => import("../views/Smartsetup/Smartsetup"));
const Linelist = React.lazy(() => import("../views/Linelist/Linelist"));
const Maps = React.lazy(() => import("../views/Maps/Map"));
const Analytics = React.lazy(() => import("../views/Analytics"));
const Reports = React.lazy(() => import("../views/Reports/Reports"));
const Efficiency = React.lazy(() => import("../views/Indicators/Efficiency"));
const Pathway = React.lazy(() => import("../views/Dashboard/Pathway"));
const NewPathWay = React.lazy(() => import("../views/Dashboard/NewPathway"));
const CLMIndicators = React.lazy(() =>
  import("../views/Indicators/CLMIndicators")
);
const Resolution = React.lazy(() => import("../views/Indicators/Resolution"));
const Translation = React.lazy(() => import("../views/Translation"));
const ConfigurationFilter = React.lazy(() =>
  import("../views/Configuration/ConfigurationFilter")
);
const UserManagement = React.lazy(() =>
  import("../views/User/Usermanagement/UserManagement")
);
const ComponentManagement = React.lazy(() =>
  import("../views/User/Componentmanagement/ComponentManagement")
);
const RoleManagement = React.lazy(() =>
  import("../views/User/Rolemanagement/RoleManagement")
);
const ForumManagement = React.lazy(() =>
  import("../views/User/Forummanagement")
);
const SurveyCharts = React.lazy(() => import("../views/Charts/Survey"));
const ServicesCharts = React.lazy(() => import("../views/Charts/Services"));
const BotConversations = React.lazy(() =>
  import("../views/User/Usermanagement/BotConversations")
);
const OperationalIndicators = React.lazy(() =>
  import("../views/Dashboard/OperationalIndicators")
);
const Chat = React.lazy(() => import("../views/Chat/Chat"));
const ChartsData = React.lazy(() => import("../views/ChartsRepresentation"));
const ChartsCongfig = React.lazy(() => import("../views/ChartsConfiguration"));
const SuccessReport = React.lazy(() => import("../views/Successreport/Inbox"));
const MongoDBCharts = React.lazy(() => import("../views/MongoDBCharts"));
const CommunityLine = React.lazy(() => import("../views/CommunityLineList"));
const LinelistPages = React.lazy(() =>
  import("../views/CommunityLineList/LinelistPages")
);
const ReminderActivityTracker = React.lazy(() =>
  import("../views/ReminderActivityTracker/index")
);

const Operational = React.lazy(() => import("../views/Operational"));
const FacilityLineList = React.lazy(() => import("../views/FacilityLineList"));
const ReportedUsers = React.lazy(() =>
  import("../views/User/Reported Users/ReportedUsers")
);

const OperationalInformation = React.lazy(() =>
  import("../views/OperationalInformation")
);
const OperationalStatistics = React.lazy(() =>
  import("../views/OperationalStatistics")
);
const CommunityBroadcast = React.lazy(() =>
  import("../views/User/Usermanagement/CommunityBroadcast")
);
const DemographicProfile = React.lazy(() =>
  import("../views/DemographicProfile")
);
const ConfigurationMap = React.lazy(() =>
  import("../views/Configuration/ConfigurationMap")
);

const Dashboardoverview = React.lazy(() =>
  import("../views/Dashboardoverview")
);
const UserView = React.lazy(() =>
  import("../views/User/Usermanagement/UserView")
);
const DownloadOverviewPage = React.lazy(() =>
  import("../views/Dashboard/DownloadOverviewPage")
);
const DownloadOverviewPageSecond = React.lazy(() =>
  import("../views/Dashboard/DownloadOverviewPageSecond")
);
const DownloadOverviewPageSecondclone = React.lazy(() =>
  import("../views/Dashboard/DownloadOverviewPageSecondclone")
);

const DownloadOverviewPageSecondcloneInt = React.lazy(() =>
  import("../views/Dashboard/DownloadOverviewPageSecondcloneInt")
);

const DownloadPdf2 = React.lazy(() =>
  import("../views/Dashboard/DownloadPdf2")
);

const UserOnboarding = React.lazy(() =>
  import("../views/User/UserOnboarding/UserOnboarding.js")
);

const PepoleReported = React.lazy(() =>
  import("../views/PepoleReported/PepoleReported.js")
);

const CaseStatistics = React.lazy(() =>
  import("../views/CasesStatistics/CasesStatistics")
);
const UserStatistics = React.lazy(() =>
  import("../views/UserStatistics/UserStatistics")
);

const AttendanceReport = React.lazy(() =>
  import("../views/AttendanceReport/AttendanceReport")
);

const ReportStatistics = React.lazy(() =>
  import("../views/ReportStatistcis/ReportStatistics")
);

const HybridModel = React.lazy(() =>
  import("../views/HybridModel/HybridModel")
);

const MEReport = React.lazy(() => import("../views/Dashboard/MEReport"));

const MasterLocation = React.lazy(() =>
  import("../views/Dashboard/MasterLocation")
);

const Profiles = React.lazy(() => import("../views/User/Profiles/Profiles"));
const Applicants = React.lazy(() =>
  import("../views/User/Applicants/Applicants")
);

const SuperUserApproval = React.lazy(() =>
  import("../views/User/Usermanagement/SuperUserApproval/SuperUserApproval")
);

const Organizations = React.lazy(() =>
  import("../views/User/Organizations/Organizations")
);
const HealthWorkerStatistics = React.lazy(() =>
  import("../views/HealthWorkerStatistics/HealthWorkerStatistics")
);

const Multimedia = React.lazy(() =>
  import("../views/Multimedia/Multimedia.js")
);

const DrugStockSurvey = React.lazy(() =>
  import("../views/SurveyAnalysis/DrugStockOutSurvey/DrugStockSurvey.js")
);

const TBStigmaSurvey = React.lazy(() =>
  import("../views/SurveyAnalysis/TBStigmaSurvey/TBStigmaSurvey.js")
);

const ChildHoodTBSurvey = React.lazy(() =>
  import("../views/SurveyAnalysis/ChildHoodTBSurey/ChildHoodTBSurvey.js")
);

const dashboardRoutes = [
  /* Multilevel Routes */
  {
    path: "/smartsetup",
    name: "Smart Set-Up",
    displayName: "Smart Set-Up",
    icon: "fa fa-cog",
    multilevel: true,
  },
  {
    path: "/home",
    name: "Home",
    displayName: "Home",
    icon: "fas fa-home",
    component: Home,
  },
  // {
  //   path: "/responsedashboard",
  //   name: "Response Dashboard",
  //   displayName: "Response Dashboard",
  //   icon: "fas fa-inbox",
  //   multilevel: true,
  // },
  {
    path: "/dashboard",
    name: "Accountability Dashboard",
    displayName: "Accountability Dashboard",
    icon: "fas fa-chart-line",
    multilevel: true,
  },
  {
    path: "/usermanagement",
    name: "User Management",
    displayName: "User Management",
    icon: "fas fa-users",
    multilevel: true,
  },
  {
    path: "/userOnboarding",
    name: "User Onboarding",
    displayName: "User Onboarding",
    component: UserOnboarding,
  },
  {
    path: "/pepoleReported",
    icon: "fa fa-user",
    multilevel: false,
    name: "Pepole Reported",
    displayName: "Pepole Reported",
    component: PepoleReported,
  },
  {
    path: "/mongodbcharts",
    name: "MongoDb charts",
    displayName: "MongoDb charts",
    icon: "fas fa-chart-line",
    multilevel: true,
  },
  {
    path: "/casestatistics",
    name: "Case Statistics",
    displayName: "Case Statistics",
    icon: "fas fa-chart-pie",
    multilevel: false,
    component: CaseStatistics,
  },
  {
    path: "/userstatistics",
    name: "User Statistics",
    displayName: "User Statistics",
    icon: "fas fa-chart-bar",
    multilevel: false,
    component: UserStatistics,
  },
  {
    path: "/attentancereport",
    name: "Attendance Reports",
    displayName: "Attendance Reports",
    icon: "fas fa-chart-pie",
    multilevel: false,
    component: AttendanceReport,
  },
  {
    path: "/reportstatistics",
    name: "Report Statistics",
    displayName: "Report Statistics",
    icon: "fas fa-chart-pie",
    multilevel: false,
    component: ReportStatistics,
  },
  {
    path: "/programdashboard",
    name: "Program Dashboard",
    displayName: "Program Dashboard",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: DownloadOverviewPageSecondcloneInt,
    //component:DownloadOverviewPageSecond
  },
  {
    path: "/operationaloverview",
    name: "Operational Dashboard",
    displayName: "Operational Dashboard",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: Operational,
  },
  {
    path: "/responsedashboard",
    name: "Response Dashboard",
    displayName: "Response Dashboard",
    icon: "fas fa-inbox",
    multilevel: false,
    component: Inbox,
  },
  {
    path: "/clmdashboard",
    name: "CLM Dashboard",
    displayName: "CLM Dashboard",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: DownloadOverviewPageSecondcloneInt,
  },
  {
    path: "/operationaloverview",
    name: "Operational Dashboard",
    displayName: "Operational Dashboard",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: Operational,
  },
  {
    path: "/healthWorkerStatistics",
    name: "Health Worker Statistics",
    displayName: "Health Worker Statistics",
    icon: "fa fa-users",
    multilevel: false,
    component: HealthWorkerStatistics,
  },
  // {
  //   path: "/inbox",
  //   name: "Response Dashboard",
  //   displayName: "Response Dashboard",
  //   icon: "fas fa-inbox",
  //   multilevel: false,
  //   component: Inbox,
  // },
  {
    path: "/communitylinelist",
    name: "Line List",
    displayName: "Line List",
    icon: "fas fa-chart-line",
    multilevel: false,
    // component: CommunityLine
    component: LinelistPages,
  },

  {
    path: "/interventions",
    name: "Interventions",
    displayName: "Interventions",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: Analytics,
  },

  {
    path: "/countrysnapshot",
    name: "Country Snapshot",
    displayName: "Country Snapshot",
    icon: "fas fa-chart-line",
    component: DownloadOverviewPage,
  },
  {
    path: "/advanceoverview",
    name: "Advance Overview",
    displayName: "Advance Overview",
    icon: "fas fa-chart-line",
    //component: DownloadOverviewPageSecond,
    component: DownloadOverviewPageSecondcloneInt,
  },
  {
    path: "/advanceoverviewclone",
    name: "Advance Overview clone",
    displayName: "Advance Overview clone",
    icon: "fas fa-chart-line",
    // component: DownloadOverviewPageSecondclone,
  },
  {
    path: "/advanceoverviewintegrated",
    name: "Advance Overview Integrated",
    displayName: "Advance Overview Integrated",
    icon: "fas fa-chart-line",
    component: DownloadOverviewPageSecondcloneInt,
  },

  {
    path: "/pdfbackup",
    name: "PDF Backup",
    displayName: "PDF Backup",
    icon: "fas fa-chart-line",
    component: DownloadPdf2,
  },
  {
    path: "/overview",
    name: "Overview",
    displayName: "Overview",
    icon: "fas fa-chart-line",
    component: Dashboard,
  },
  {
    path: "/botconversations",
    name: "BotConversations",
    displayName: "Bot Conversations",
    icon: "fas fa-envelope-square",
    component: BotConversations,
    multilevel: false,
  },

  // added new component
  {
    path: "/clmcorrelationindicators",
    name: "CLM Correlation Indicators",
    displayName: "CLM Correlation Indicators",
    icon: "fas fa-chart-line",
    component: Pathway,
  },
  {
    path: "/newclmcorrelationindicators",
    name: "New CLM Correlation Indicators",
    displayName: "CLM Correlation Indicators",
    icon: "fas fa-chart-line",
    component: NewPathWay,
  },
  /* Single Routes */
  {
    path: "/setup",
    name: "Setup",
    displayName: "Smart Set-Up",
    icon: "fa fa-cog",
    component: SmartSetUp,
  },
  {
    path: "/indicatoroverview",
    name: "Indicator Overview",
    displayName: "Indicator Overview",
    icon: "fas fa-chart-line",
    component: DashboardIndicators,
  },
  {
    path: "/inbox",
    name: "Inbox",
    displayName: "Inbox",
    icon: "fas fa-inbox",
    component: Inbox,
  },
  {
    path: "/adduser",
    name: "AddUser",
    displayName: "Add User",
    icon: "fa fa-users",
    component: UserManagement,
  },
  {
    path: "/reportedusers",
    name: "Reported Users",
    displayName: "Reported Users",
    icon: "fa fa-users",
    component: ReportedUsers,
  },
  {
    path: "/communitybroadcast",
    name: "Community Broadcast",
    displayName: "Community Broadcast",
    icon: "fa fa-users",
    component: CommunityBroadcast,
  },
  {
    path: "/managecomponents",
    name: "Manage Components",
    displayName: "Manage Components",
    icon: "fa fa-users",
    component: ComponentManagement,
  },
  {
    path: "/demographics",
    name: "Linelist",
    displayName: "Community Demographics",
    icon: "fa fa-list",
    component: Linelist,
  },
  {
    path: "/communitydemographics",
    name: "Community Demographics",
    displayName: "Community Demographics",
    icon: "fa fa-list",
    component: Linelist,
  },
  {
    path: "/analytics",
    name: "Analytics",
    displayName: "Analytics",
    icon: "fas fa-table",
    component: Analytics,
  },
  {
    path: "/responsereport",
    name: "Reports",
    displayName: "Community Response Report",
    icon: "fa fa-file",
    component: Reports,
  },
  {
    path: "/datarepresentation",
    name: "ChartsData",
    displayName: "Data Representation",
    icon: "fa fa-file",
    component: ChartsData,
  },
  {
    path: "/map",
    name: "Maps",
    displayName: "Maps",
    icon: "fa fa-map",
    component: Maps,
  },
  {
    path: "/maps",
    name: "Maps",
    displayName: "Maps",
    icon: "fa fa-map",
    component: Maps,
  },
  {
    path: "/responseefficiency",
    name: "EfficiencyChart",
    displayName: "Response Efficiency",
    icon: "fas fa-chart-pie",
    component: Efficiency,
  },
  {
    path: "/resolution",
    name: "Resolution",
    displayName: "Resolution",
    icon: "fas fa-chart-pie",
    component: Resolution,
    // hide: true,
  },
  {
    path: "/reportedchallenges",
    name: "clmIndicators",
    displayName: "Reported Challenges",
    icon: "fas fa-chart-pie",
    component: CLMIndicators,
    // component: SurveyCharts,
    // component: ServicesCharts,
  },
  {
    path: "/translation",
    name: "Translation",
    displayName: "Translation",
    icon: "fa fa-language",
    component: Translation,
  },
  {
    path: "/configurefilter",
    name: "Configure Filter",
    displayName: "Configure Filter",
    icon: "fa fa-language",
    component: ConfigurationFilter,
  },
  {
    path: "/configurecharts",
    name: "Configure Charts",
    displayName: "Configure Charts",
    icon: "fa fa-language",
    component: ChartsCongfig,
  },
  {
    path: "/rolemanagement",
    name: "RoleManagement",
    displayName: "Role Management",
    icon: "fa fa-language",
    component: RoleManagement,
  },
  {
    path: "/forummanagement",
    name: "Forum Management",
    displayName: "Forum Management",
    icon: "fa fa-users-cog",
    component: ForumManagement,
  },
  {
    path: "/surveyindicators",
    name: "Survey Indicators",
    displayName: "Survey Indicators",
    icon: "fas fa-chart-pie",
    component: SurveyCharts,
  },
  {
    path: "/serviceindicators",
    name: "Service Indicators",
    displayName: "Service Indicators",
    icon: "fas fa-chart-pie",
    component: ServicesCharts,
  }, //
  {
    path: "/communitylinelist",
    name: "Community Line List",
    displayName: "Community Line List",
    icon: "fas fa-chart-pie",
    component: LinelistPages,
  },
  {
    path: "/linelist",
    name: "Line List",
    displayName: "Line List",
    icon: "fas fa-table",
    component: CommunityLine,
  },
  {
    path: "/reminderactivitytracker",
    name: "Reminder Activity Tracker",
    displayName: "Reminder Activity Tracker",
    icon: "fas fa-chart-pie",
    component: ReminderActivityTracker,
  },

  {
    path: "/facilitylinelist",
    name: "Facility Line List",
    displayName: "Facility Line List",
    icon: "fas fa-chart-pie",
    component: FacilityLineList,
  },
  {
    path: "/demographicprofile",
    name: "Demographic Profile",
    displayName: "Demographic Profile",
    icon: "fas fa-chart-pie",
    component: DemographicProfile,
  },
  {
    path: "/operationalindicators",
    name: "Operational Indicators",
    displayName: "Operational Indicators",
    icon: "fas fa-chart-pie",
    component: OperationalIndicators,
  },
  {
    path: "/userchat",
    name: "User Chat",
    displayName: "User Chat",
    icon: "fas fa-comments",
    component: Chat,
  },
  {
    path: "/successreport",
    name: "Success Report",
    displayName: "Success Report",
    icon: "fas fa-comments",
    component: SuccessReport,
  },
  {
    path: "/mongodbcharts",
    name: "MongoDB Charts",
    displayName: "MongoDB Charts",
    icon: "fas fa-comments",
    component: MongoDBCharts,
  },
  {
    path: "/aidashboard",
    name: "AI dashboard",
    displayName: "AI dashboard",
    icon: "fas fa-chart-pie",
    component: OperationalIndicators,
  },
  {
    path: "/operationaloverview",
    name: "Operational Overview",
    displayName: "Operational Overview",
    icon: "fas fa-chart-pie",
    component: Operational,
  },
  {
    path: "/operationalinformation",
    name: "Operational Information",
    displayName: "Operational Information",
    icon: "fas fa-chart-pie",
    component: OperationalInformation,
  },
  {
    path: "/operationalstatistics",
    name: "Operational Statistics",
    displayName: "Operational Statistics",
    icon: "fas fa-chart-pie",
    component: OperationalStatistics,
  },
  {
    path: "/configuremap",
    name: "Configure Map",
    displayName: "Configure Map",
    icon: "fa fa-language",
    component: ConfigurationMap,
  },
  {
    path: "/dashboardoverview",
    name: "Dashboard Overview",
    displayName: "Dashboard Overview",
    icon: "fas fa-chart-pie",
    component: Dashboardoverview,
  },
  {
    path: "/userview",
    name: "User View",
    displayName: "User View",
    icon: "fas fa-chart-pie",
    component: UserView,
  },
  {
    path: "/accessconfiguration",
    name: "Access Configuration",
    displayName: "Access Configuration",
    icon: "fas fa-cogs",
    component: HybridModel,
  },
  {
    path: "/mneclmreport",
    name: "M&E CLM Report",
    displayName: "M&E CLM Report",
    icon: "fas fa-file-alt",
    component: MEReport,
  },
  {
    path: "/masterlocation",
    name: "Master Location",
    displayName: "Master Location",
    icon: "fas fa-location-arrow",
    component: MasterLocation,
  },
  {
    path: "/profiles",
    name: "Profiles",
    displayName: "Profiles",
    icon: "fa fa-users",
    component: Profiles,
  },
  {
    path: "/applicants",
    name: "Applicants",
    displayName: "Applicants",
    icon: "fa fa-users",
    component: Applicants,
  },
  {
    path: "/superUserApproval",
    name: "Super User Approval",
    displayName: "Super User Approval",
    icon: "fa fa-users",
    component: SuperUserApproval,
  },
  {
    path: "/reportedusers",
    name: "Reported Users",
    displayName: "Reported Users",
    icon: "fa fa-users",
    component: ReportedUsers,
  },
  {
    path: "/userusage",
    name: "User Usage",
    displayName: "User Usage",
    icon: "fas fa-chart-line",
    multilevel: false,
    component: UserUsage,
  },
  {
    path: "/organizations",
    name: "Organizations",
    displayName: "Organizations",
    icon: "fa fa-users",
    component: Organizations,
  },
  /* {
    redirect: true,
    path: "/",
    to: "/setup",
    name: "Smart Set-Up",
    displayName: "Smart Set-Up",
    // displayName:'Smart Set-Up'
  }, */
  {
    path: "/userReward",
    name: "User Reward",
    displayName: "User Reward",
    icon: "fa fa-ribbon",
    multilevel: false,
    component: UserReward,
  },
  {
    path: "/pollAnalytics",
    name: "Poll Analytics",
    displayName: "Poll Analytics",
    icon: "fa fa-flag",
    multilevel: false,
    component: PollAnalytics,
  },
  {
    path: "/multimediainbox",
    name: "Multimedia inbox",
    displayName: "Multimedia inbox",
    icon: "fa fa-flag",
    multilevel: false,
    component: Multimedia,
  },
  {
    path: "/drugstocksurvey",
    name: "Drug Stock Survey",
    displayName: "Drug Stock Survey",
    icon: "fa fa-flag",
    multilevel: false,
    component: DrugStockSurvey,
  },
  {
    path: "/tbstigmasurvey",
    name: "TB Stigma Survey",
    displayName: "TB Stigma Survey",
    icon: "fa fa-flag",
    multilevel: false,
    component: TBStigmaSurvey,
  },
  {
    path: "/childhoodtbsurvey",
    name: "Childhood TB Survey",
    displayName: "Childhood TB Survey",
    icon: "fa fa-flag",
    multilevel: false,
    component: ChildHoodTBSurvey,
  },

  {
    redirect: true,
    path: "/",
    to: "/home",
    name: "Home",
    displayName: "Home",
  },
];

export default dashboardRoutes;