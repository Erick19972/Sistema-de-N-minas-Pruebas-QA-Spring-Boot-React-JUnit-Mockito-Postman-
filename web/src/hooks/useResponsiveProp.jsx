import { useMediaQuery } from "react-responsive";

export const useResponsiveProp = (propArray) => {
  const isMobile = useMediaQuery({ maxWidth: 700 }); // iPhone 14 width
  const isTablet = useMediaQuery({ minWidth: 701, maxWidth: 1080 }); // Tablet range
  const isDesktop = useMediaQuery({ minWidth: 1081 }); // Desktop

  const [mobile, tablet, desktop] = propArray.length === 1 
    ? [propArray[0], propArray[0], propArray[0]] // 1 value: same for all
    : propArray.length === 2 
    ? [propArray[0], propArray[0], propArray[1]] // 2 values: tablet, desktop (mobile = tablet)
    : propArray; // 3 values: mobile, tablet, desktop

  if (isMobile) return mobile;
  if (isTablet) return tablet;
  if (isDesktop) return desktop;
  return desktop; // Default to desktop
};