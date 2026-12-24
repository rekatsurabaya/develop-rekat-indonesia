import React from "react";
import "./TreeGraph.css";

function TreeGraph() {
  return (
    <svg width="300" height="200">
      {/* <!-- Horizontal Line --> */}
      <line class="line" x1="10" y1="100" x2="30" y2="100" />
      {/* <!-- Vertical Line --> */}
      <line class="line" x1="30" y1="100" x2="80" y2="10" />
      {/* <!-- Reversed Vertical Line --> */}
      <line class="line" x1="30" y1="100" x2="80" y2="180" />
      {/* <!-- New Horizontal Line at the top --> */}
      <line class="line" x1="80" y1="10" x2="130" y2="10" />
      {/* <!-- New Horizontal Line at the bottom --> */}
      <line class="line" x1="80" y1="180" x2="130" y2="180" />
      {/* <!-- New line moving to the right --> */}
    </svg>
  );
}

export default TreeGraph;
