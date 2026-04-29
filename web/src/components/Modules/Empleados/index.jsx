import {
  Heading,
  HStack,
  Image,
  Text,
  VStack,
  Grid,
  GridItem,
} from "@chakra-ui/react";
import { BsInstagram, BsTwitterX } from "react-icons/bs";
import { FaSquareFacebook } from "react-icons/fa6";

export default function Empleados() {
  return (
    <VStack justify={"space-between"} h={"100vh"} w={"100vw"}>
      <Header />
      <Body />
      <Footer />
    </VStack>
  );
}

function Header() {
  return (
    <HStack
      bg={"red.400"}
      w={"100%"}
      justify={"space-between"}
      px={"5rem"}
      py={"0.5rem"}
    >
      <HeaderLogo />
      <Heading color={"white"}>=</Heading>
    </HStack>
  );
}

function HeaderLogo() {
  return (
    <HStack>
      <Heading fontSize={"md"} color={"white"}>
        SIAPSEZ
      </Heading>
      <Heading fontSize={"md"} color={"white"}>
        ICONO
      </Heading>
    </HStack>
  );
}

function Body() {
  return (
    <Grid templateRows="auto 1fr" h="100vh" w={"100%"} px={"5rem"} py={"2rem"}>
      <BreadcrumbsSEZ />

      <Grid templateColumns="75% 25%">
        <MainSection />
        <SideSection />
      </Grid>
    </Grid>
  );
}

function BreadcrumbsSEZ() {
  return (
    <GridItem w="100%">
      <Text m={0}>inicio / buscar</Text>
      <Heading color={"red.400"}>Portal Del Empleado</Heading>
    </GridItem>
  );
}

function MainSection() {
  return (
    <VStack>
      <MainMenu />
      <Image src="promocionMesaTrabajo.png" />
    </VStack>
  );
}

function MainMenu() {
  const menuItems = [
    "Historial Laboral",
    "Historial Curricular",
    "Nómina y Pagos",
    "Tarjeta Checadora",
    "Historial de Faltas",
    "Licencias y Permisos",
  ];
  return (
    <Grid templateColumns={"1fr 1fr 1fr"} w={"100%"} columnGap={"5rem"} gap={"3rem"} mb={"5rem"}>
      {menuItems.map((title) => {
        return <MenuItem key={title}>{title}</MenuItem>;
      })}
    </Grid>
  );
}

function MenuItem({ children }) {
  return (
    <HStack bg={"red.400"} color={"white"} py={"1.5rem"} px={"2rem"}>
      <Heading m={0} color={"white"} fontSize={"1.5rem"}>{children}</Heading>
    </HStack>
  );
}

function SideSection() {
  return (
    <GridItem bg="red.200">
      Resumen Datos del Empleado / Noticias extra
    </GridItem>
  );
}

function Footer() {
  return (
    <HStack
      bg={"red.400"}
      w={"100%"}
      py={"2.5rem"}
      px={"5rem"}
      justify={"space-between"}
    >
      <LogoAndLocation />
      <Directorio />
    </HStack>
  );
}

function LogoAndLocation() {
  return <Image src="logo-2021-2027.png" w={"10rem"} />;
}

function Directorio() {
  return (
    <VStack align={"flex-end"} gap={1} fontSize={"sm"} color={"white"}>
      <Text mb={0} color={"white"}>
        Directorio
      </Text>
      <Text mb={0} color={"white"}>
        +52 492 923 96 00
      </Text>
      <Text mb={0} color={"white"}>
        contacto@seduzac.com
      </Text>
      <HStack mt={"0.5rem"}>
        <BsTwitterX />
        <BsInstagram />
        <FaSquareFacebook />
      </HStack>
    </VStack>
  );
}
